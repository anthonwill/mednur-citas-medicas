package com.mednur.service;

import com.mednur.dao.ContabilidadDAO;
import com.mednur.model.CuentaPorCobrar;
import com.mednur.model.Pago;
import com.mednur.model.enums.EstadoCuenta;
import com.mednur.model.enums.MetodoPago;
import com.mednur.util.ConexionBD;
import com.mednur.util.SessionManager;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ContabilidadService — Registra pagos de manera transaccional sobre CuentaPorCobrar.
 * Nota: El trigger trg_pago_after_insert actualiza automáticamente saldo_pendiente,
 * id_estado_pago y escribe en log_auditoria.
 */
public class ContabilidadService {

    private final ContabilidadDAO contabilidadDAO = new ContabilidadDAO();

    public Pago registrarPago(int idCuenta, double monto, MetodoPago metodo, String numeroComprobante)
            throws SQLException {
        CuentaPorCobrar cuenta = contabilidadDAO.buscarCuentaPorId(idCuenta);
        if (cuenta == null) {
            throw new IllegalArgumentException("Cuenta por cobrar #" + idCuenta + " no encontrada.");
        }
        if (cuenta.getEstadoPago() == EstadoCuenta.ANULADO) {
            throw new IllegalStateException("No se puede registrar un pago sobre una cuenta ANULADA.");
        }
        if (cuenta.getEstadoPago() == EstadoCuenta.PAGADO || cuenta.getSaldoPendiente() <= 0) {
            throw new IllegalStateException("Esta cuenta ya se encuentra completamente PAGADA.");
        }
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto del pago debe ser mayor a 0.");
        }
        if (monto > cuenta.getSaldoPendiente() + 0.001) {
            throw new IllegalArgumentException(String.format(
                    "El monto (Bs %.2f) supera el saldo pendiente (Bs %.2f).", monto, cuenta.getSaldoPendiente()));
        }

        String comprobante = (numeroComprobante == null || numeroComprobante.isBlank())
                ? generarComprobante(metodo)
                : numeroComprobante.trim();

        ConexionBD bd = ConexionBD.getInstancia();
        try {
            bd.iniciarTransaccion();
            Pago pago = new Pago();
            pago.setIdCuenta(idCuenta);
            pago.setMontoPagado(monto);
            pago.setMetodoPago(metodo);
            pago.setFechaPago(LocalDateTime.now());
            pago.setNumeroComprobante(comprobante);
            int idUsr = SessionManager.getInstancia().getIdUsuario();
            if (idUsr > 0) pago.setRegistradoPor(idUsr);

            contabilidadDAO.insertarPago(pago);
            bd.commit();
            return pago;
        } catch (SQLException ex) {
            bd.rollback();
            throw ex;
        }
    }

    private String generarComprobante(MetodoPago metodo) {
        String prefijo;
        switch (metodo) {
            case EFECTIVO:        prefijo = "EF"; break;
            case TARJETA_DEBITO:  prefijo = "TD"; break;
            case TARJETA_CREDITO: prefijo = "TC"; break;
            case TRANSFERENCIA:   prefijo = "TR"; break;
            case SEGURO_MEDICO:   prefijo = "SM"; break;
            default:              prefijo = "PG"; break;
        }
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmmss"));
        return "COMP-" + prefijo + "-" + ts;
    }
}
