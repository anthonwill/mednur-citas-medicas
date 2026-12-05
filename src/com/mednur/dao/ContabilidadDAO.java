package com.mednur.dao;

import com.mednur.model.CatalogoCosto;
import com.mednur.model.CuentaPorCobrar;
import com.mednur.model.Pago;
import com.mednur.model.enums.EstadoCuenta;
import com.mednur.model.enums.MetodoPago;
import com.mednur.util.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ContabilidadDAO — Acceso a datos para CatalogoCosto, CuentaPorCobrar y Pago.
 */
public class ContabilidadDAO {

    // ── Catálogo de Costos ─────────────────────────────────────────
    public List<CatalogoCosto> listarCatalogoCostos() throws SQLException {
        String sql = "SELECT id_costo, nombre_concepto, monto_base, descripcion, estado "
                + "FROM catalogo_costo ORDER BY id_costo";
        List<CatalogoCosto> lista = new ArrayList<>();
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new CatalogoCosto(
                        rs.getInt("id_costo"),
                        rs.getString("nombre_concepto"),
                        rs.getDouble("monto_base"),
                        rs.getString("descripcion"),
                        rs.getBoolean("estado")
                ));
            }
        }
        return lista;
    }

    public CatalogoCosto buscarCostoParaMedico(int idMedico) throws SQLException {
        String sql = "SELECT cc.id_costo, cc.nombre_concepto, cc.monto_base, cc.descripcion, cc.estado "
                + "FROM catalogo_costo cc "
                + "JOIN medico m ON m.id_persona = ? "
                + "JOIN especialidad e ON m.id_especialidad = e.id_especialidad "
                + "WHERE cc.estado = 1 "
                + "ORDER BY CASE WHEN cc.nombre_concepto LIKE CONCAT('%', LEFT(e.nombre, 6), '%') THEN 0 ELSE 1 END, cc.id_costo "
                + "LIMIT 1";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMedico);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new CatalogoCosto(
                            rs.getInt("id_costo"),
                            rs.getString("nombre_concepto"),
                            rs.getDouble("monto_base"),
                            rs.getString("descripcion"),
                            rs.getBoolean("estado")
                    );
                }
            }
        }
        return null;
    }

    public int insertarCosto(CatalogoCosto c) throws SQLException {
        String sql = "INSERT INTO catalogo_costo (nombre_concepto, monto_base, descripcion, estado) VALUES (?, ?, ?, ?)";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNombreConcepto());
            ps.setDouble(2, c.getMontoBase());
            ps.setString(3, c.getDescripcion());
            ps.setBoolean(4, c.isEstado());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    c.setIdCosto(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public void actualizarCosto(CatalogoCosto c) throws SQLException {
        String sql = "UPDATE catalogo_costo SET nombre_concepto=?, monto_base=?, descripcion=?, estado=? WHERE id_costo=?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNombreConcepto());
            ps.setDouble(2, c.getMontoBase());
            ps.setString(3, c.getDescripcion());
            ps.setBoolean(4, c.isEstado());
            ps.setInt(5, c.getIdCosto());
            ps.executeUpdate();
        }
    }

    // ── Cuentas por Cobrar ─────────────────────────────────────────
    private static final String SELECT_CUENTAS =
            "SELECT cxc.id_cuenta, cxc.id_cita, cxc.id_costo, cxc.id_paciente, "
            + "cxc.monto_total, cxc.saldo_pendiente, ec.nombre AS estado_nombre, cxc.fecha_emision, "
            + "CONCAT(pp.nombres, ' ', pp.apellidos) AS paciente_nombre, cc.nombre_concepto "
            + "FROM cuenta_por_cobrar cxc "
            + "JOIN persona pp ON cxc.id_paciente = pp.id_persona "
            + "JOIN catalogo_costo cc ON cxc.id_costo = cc.id_costo "
            + "JOIN estado_cuenta ec ON cxc.id_estado_pago = ec.id_estado ";

    public List<CuentaPorCobrar> listarCuentas(String filtroEstado) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_CUENTAS);
        boolean filtrar = filtroEstado != null && !filtroEstado.isBlank() && !"TODOS".equalsIgnoreCase(filtroEstado);
        if (filtrar) sql.append("WHERE ec.nombre = ? ");
        sql.append("ORDER BY cxc.fecha_emision DESC, cxc.id_cuenta DESC");

        List<CuentaPorCobrar> lista = new ArrayList<>();
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (filtrar) ps.setString(1, filtroEstado);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapearCuenta(rs));
            }
        }
        return lista;
    }

    public CuentaPorCobrar buscarCuentaPorId(int idCuenta) throws SQLException {
        String sql = SELECT_CUENTAS + "WHERE cxc.id_cuenta = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCuenta);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapearCuenta(rs);
            }
        }
        return null;
    }

    public int crearCuentaParaCita(int idCita, int idCosto, int idPaciente, double monto) throws SQLException {
        String sql = "INSERT INTO cuenta_por_cobrar (id_cita, id_costo, id_paciente, monto_total, saldo_pendiente, id_estado_pago) "
                + "VALUES (?, ?, ?, ?, ?, (SELECT id_estado FROM estado_cuenta WHERE nombre = 'PENDIENTE'))";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idCita);
            ps.setInt(2, idCosto);
            ps.setInt(3, idPaciente);
            ps.setDouble(4, monto);
            ps.setDouble(5, monto);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    public void anularCuentaPorCita(int idCita) throws SQLException {
        String sql = "UPDATE cuenta_por_cobrar "
                + "SET id_estado_pago = (SELECT id_estado FROM estado_cuenta WHERE nombre = 'ANULADO'), "
                + "saldo_pendiente = 0 "
                + "WHERE id_cita = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            ps.executeUpdate();
        }
    }

    // ── Pagos ──────────────────────────────────────────────────────
    public List<Pago> listarPagosPorCuenta(int idCuenta) throws SQLException {
        String sql = "SELECT p.id_pago, p.id_cuenta, p.monto_pagado, mp.nombre AS metodo_nombre, "
                + "p.fecha_pago, p.numero_comprobante, p.registrado_por "
                + "FROM pago p JOIN metodo_pago mp ON p.id_metodo_pago = mp.id_metodo "
                + "WHERE p.id_cuenta = ? ORDER BY p.fecha_pago DESC";
        List<Pago> lista = new ArrayList<>();
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCuenta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapearPago(rs));
            }
        }
        return lista;
    }

    public List<Pago> listarTodosLosPagos() throws SQLException {
        String sql = "SELECT p.id_pago, p.id_cuenta, p.monto_pagado, mp.nombre AS metodo_nombre, "
                + "p.fecha_pago, p.numero_comprobante, p.registrado_por "
                + "FROM pago p JOIN metodo_pago mp ON p.id_metodo_pago = mp.id_metodo "
                + "ORDER BY p.fecha_pago DESC";
        List<Pago> lista = new ArrayList<>();
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapearPago(rs));
        }
        return lista;
    }

    public int insertarPago(Pago pago) throws SQLException {
        String sql = "INSERT INTO pago (id_cuenta, monto_pagado, id_metodo_pago, numero_comprobante, registrado_por) "
                + "VALUES (?, ?, (SELECT id_metodo FROM metodo_pago WHERE nombre = ?), ?, ?)";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, pago.getIdCuenta());
            ps.setDouble(2, pago.getMontoPagado());
            ps.setString(3, pago.getMetodoPago().name());
            ps.setString(4, pago.getNumeroComprobante());
            if (pago.getRegistradoPor() != null && pago.getRegistradoPor() > 0) ps.setInt(5, pago.getRegistradoPor());
            else ps.setNull(5, Types.INTEGER);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    pago.setIdPago(id);
                    return id;
                }
            }
        }
        throw new SQLException("No se pudo insertar el pago.");
    }

    // ── Comprobante Oficial de Pago ────────────────────────────────
    public static class DetalleComprobante {
        public int idPago;
        public int idCuenta;
        public int idCita;
        public String numeroComprobante;
        public String fechaPago;
        public double montoPagado;
        public String metodoPago;
        public String pacienteNombre;
        public String pacienteCI;
        public String historiaClinica;
        public String medicoNombre;
        public String especialidad;
        public String concepto;
        public double montoTotalCuenta;
        public double saldoPendienteCuenta;
        public String estadoCuenta;
        public String cajero;
    }

    public DetalleComprobante obtenerDetalleComprobante(int idPago) throws SQLException {
        String sql = "SELECT p.id_pago, p.id_cuenta, cxc.id_cita, p.numero_comprobante, "
                + "DATE_FORMAT(p.fecha_pago, '%d/%m/%Y %H:%i:%s') AS fecha_pago_fmt, "
                + "p.monto_pagado, mp.nombre AS metodo_pago, "
                + "CONCAT(pp.nombres, ' ', pp.apellidos) AS paciente_nombre, pp.documento_identidad AS paciente_ci, "
                + "pa.numero_historia_clinica, "
                + "CONCAT(pm.nombres, ' ', pm.apellidos) AS medico_nombre, e.nombre AS especialidad, "
                + "cc.nombre_concepto, cxc.monto_total, cxc.saldo_pendiente, ec.nombre AS estado_cuenta, "
                + "IFNULL(u.username, 'sistema') AS cajero "
                + "FROM pago p "
                + "JOIN metodo_pago mp ON p.id_metodo_pago = mp.id_metodo "
                + "JOIN cuenta_por_cobrar cxc ON p.id_cuenta = cxc.id_cuenta "
                + "JOIN estado_cuenta ec ON cxc.id_estado_pago = ec.id_estado "
                + "JOIN catalogo_costo cc ON cxc.id_costo = cc.id_costo "
                + "JOIN cita c ON cxc.id_cita = c.id_cita "
                + "JOIN paciente pa ON cxc.id_paciente = pa.id_persona "
                + "JOIN persona pp ON pa.id_persona = pp.id_persona "
                + "JOIN medico m ON c.id_medico = m.id_persona "
                + "JOIN persona pm ON m.id_persona = pm.id_persona "
                + "JOIN especialidad e ON m.id_especialidad = e.id_especialidad "
                + "LEFT JOIN usuario u ON p.registrado_por = u.id_usuario "
                + "WHERE p.id_pago = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPago);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    DetalleComprobante d = new DetalleComprobante();
                    d.idPago               = rs.getInt("id_pago");
                    d.idCuenta             = rs.getInt("id_cuenta");
                    d.idCita               = rs.getInt("id_cita");
                    d.numeroComprobante    = rs.getString("numero_comprobante");
                    d.fechaPago            = rs.getString("fecha_pago_fmt");
                    d.montoPagado          = rs.getDouble("monto_pagado");
                    d.metodoPago           = rs.getString("metodo_pago");
                    d.pacienteNombre       = rs.getString("paciente_nombre");
                    d.pacienteCI           = rs.getString("paciente_ci");
                    d.historiaClinica      = rs.getString("numero_historia_clinica");
                    d.medicoNombre         = rs.getString("medico_nombre");
                    d.especialidad         = rs.getString("especialidad");
                    d.concepto             = rs.getString("nombre_concepto");
                    d.montoTotalCuenta     = rs.getDouble("monto_total");
                    d.saldoPendienteCuenta = rs.getDouble("saldo_pendiente");
                    d.estadoCuenta         = rs.getString("estado_cuenta");
                    d.cajero               = rs.getString("cajero");
                    return d;
                }
            }
        }
        return null;
    }

    // ── Libro Mayor Contable (Debe / Haber / Saldo Acumulado) ──────
    public static class MovimientoLibroMayor {
        public String fecha;
        public String cuentaContable;
        public String referencia;
        public String paciente;
        public String detalle;
        public double debe;
        public double haber;
        public double saldoAcumulado;
    }

    public List<MovimientoLibroMayor> listarLibroMayor(String cuentaFiltro) throws SQLException {
        // Movimientos en orden cronológico:
        // Cuenta 1101 - Cuentas por Cobrar Pacientes: Cargo (DEBE) al emitir cuenta, Abono (HABER) al pagar
        // Cuenta 1102 - Caja y Bancos (Ingresos): Ingreso (DEBE) al cobrar pago
        // Cuenta 4101 - Ingresos por Servicios Médicos: Haber al devengar consulta
        String sql = "SELECT fecha_mov, cuenta_contable, referencia, paciente, detalle, debe, haber FROM ("
                + "  SELECT cxc.fecha_emision AS fecha_mov, "
                + "         '1101 - Cuentas por Cobrar Pacientes' AS cuenta_contable, "
                + "         CONCAT('CXC-', LPAD(cxc.id_cuenta, 4, '0')) AS referencia, "
                + "         CONCAT(pp.nombres, ' ', pp.apellidos) AS paciente, "
                + "         CONCAT('Cargo por ', cc.nombre_concepto, ' (Cita #', cxc.id_cita, ')') AS detalle, "
                + "         cxc.monto_total AS debe, "
                + "         0.00 AS haber "
                + "  FROM cuenta_por_cobrar cxc "
                + "  JOIN persona pp ON cxc.id_paciente = pp.id_persona "
                + "  JOIN catalogo_costo cc ON cxc.id_costo = cc.id_costo "
                + "  JOIN estado_cuenta ec ON cxc.id_estado_pago = ec.id_estado "
                + "  WHERE ec.nombre <> 'ANULADO' "
                + "  UNION ALL "
                + "  SELECT p.fecha_pago AS fecha_mov, "
                + "         '1101 - Cuentas por Cobrar Pacientes' AS cuenta_contable, "
                + "         IFNULL(p.numero_comprobante, CONCAT('PAG-', p.id_pago)) AS referencia, "
                + "         CONCAT(pp.nombres, ' ', pp.apellidos) AS paciente, "
                + "         CONCAT('Abono ', mp.nombre, ' sobre Cuenta #', p.id_cuenta) AS detalle, "
                + "         0.00 AS debe, "
                + "         p.monto_pagado AS haber "
                + "  FROM pago p "
                + "  JOIN metodo_pago mp ON p.id_metodo_pago = mp.id_metodo "
                + "  JOIN cuenta_por_cobrar cxc ON p.id_cuenta = cxc.id_cuenta "
                + "  JOIN persona pp ON cxc.id_paciente = pp.id_persona "
                + "  UNION ALL "
                + "  SELECT p.fecha_pago AS fecha_mov, "
                + "         '1102 - Caja y Bancos (Recaudación)' AS cuenta_contable, "
                + "         IFNULL(p.numero_comprobante, CONCAT('PAG-', p.id_pago)) AS referencia, "
                + "         CONCAT(pp.nombres, ' ', pp.apellidos) AS paciente, "
                + "         CONCAT('Ingreso recaudado vía ', mp.nombre, ' — ', cc.nombre_concepto) AS detalle, "
                + "         p.monto_pagado AS debe, "
                + "         0.00 AS haber "
                + "  FROM pago p "
                + "  JOIN metodo_pago mp ON p.id_metodo_pago = mp.id_metodo "
                + "  JOIN cuenta_por_cobrar cxc ON p.id_cuenta = cxc.id_cuenta "
                + "  JOIN catalogo_costo cc ON cxc.id_costo = cc.id_costo "
                + "  JOIN persona pp ON cxc.id_paciente = pp.id_persona "
                + "  UNION ALL "
                + "  SELECT cxc.fecha_emision AS fecha_mov, "
                + "         '4101 - Ingresos por Servicios Médicos' AS cuenta_contable, "
                + "         CONCAT('CXC-', LPAD(cxc.id_cuenta, 4, '0')) AS referencia, "
                + "         CONCAT(pp.nombres, ' ', pp.apellidos) AS paciente, "
                + "         CONCAT('Servicio devengado: ', cc.nombre_concepto) AS detalle, "
                + "         0.00 AS debe, "
                + "         cxc.monto_total AS haber "
                + "  FROM cuenta_por_cobrar cxc "
                + "  JOIN persona pp ON cxc.id_paciente = pp.id_persona "
                + "  JOIN catalogo_costo cc ON cxc.id_costo = cc.id_costo "
                + "  JOIN estado_cuenta ec ON cxc.id_estado_pago = ec.id_estado "
                + "  WHERE ec.nombre <> 'ANULADO' "
                + ") mov ";

        boolean filtrar = cuentaFiltro != null && !cuentaFiltro.isBlank() && !cuentaFiltro.startsWith("TODAS");
        if (filtrar) {
            sql += "WHERE cuenta_contable = ? ";
        }
        sql += "ORDER BY cuenta_contable, fecha_mov ASC, referencia ASC";

        List<MovimientoLibroMayor> lista = new ArrayList<>();
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (filtrar) ps.setString(1, cuentaFiltro);
            try (ResultSet rs = ps.executeQuery()) {
                String cuentaActual = "";
                double saldo = 0.0;
                while (rs.next()) {
                    MovimientoLibroMayor m = new MovimientoLibroMayor();
                    Timestamp ts = rs.getTimestamp("fecha_mov");
                    m.fecha          = ts != null ? ts.toLocalDateTime().toString().replace('T', ' ') : "";
                    m.cuentaContable = rs.getString("cuenta_contable");
                    m.referencia     = rs.getString("referencia");
                    m.paciente       = rs.getString("paciente");
                    m.detalle        = rs.getString("detalle");
                    m.debe           = rs.getDouble("debe");
                    m.haber          = rs.getDouble("haber");

                    if (!m.cuentaContable.equals(cuentaActual)) {
                        cuentaActual = m.cuentaContable;
                        saldo = 0.0;
                    }
                    // Cuentas de Activo (1xxx): saldo = Debe - Haber; Ingresos (4xxx): saldo = Haber - Debe
                    if (m.cuentaContable.startsWith("4")) {
                        saldo += (m.haber - m.debe);
                    } else {
                        saldo += (m.debe - m.haber);
                    }
                    m.saldoAcumulado = saldo;
                    lista.add(m);
                }
            }
        }
        return lista;
    }

    private CuentaPorCobrar mapearCuenta(ResultSet rs) throws SQLException {
        Timestamp fe = rs.getTimestamp("fecha_emision");
        EstadoCuenta ec = EstadoCuenta.fromString(rs.getString("estado_nombre"));
        CuentaPorCobrar c = new CuentaPorCobrar(
                rs.getInt("id_cuenta"),
                rs.getInt("id_cita"),
                rs.getInt("id_costo"),
                rs.getInt("id_paciente"),
                rs.getDouble("monto_total"),
                rs.getDouble("saldo_pendiente"),
                ec,
                fe != null ? fe.toLocalDateTime() : null
        );
        c.setNombrePaciente(rs.getString("paciente_nombre"));
        c.setNombreConcepto(rs.getString("nombre_concepto"));
        c.setNombreEstado(ec.name());
        return c;
    }

    private Pago mapearPago(ResultSet rs) throws SQLException {
        Timestamp fp = rs.getTimestamp("fecha_pago");
        MetodoPago mp = MetodoPago.fromString(rs.getString("metodo_nombre"));
        Pago p = new Pago(
                rs.getInt("id_pago"),
                rs.getInt("id_cuenta"),
                rs.getDouble("monto_pagado"),
                mp,
                fp != null ? fp.toLocalDateTime() : null,
                rs.getString("numero_comprobante")
        );
        int reg = rs.getInt("registrado_por");
        p.setRegistradoPor(rs.wasNull() ? null : reg);
        p.setNombreMetodoPago(mp.name());
        return p;
    }
}
