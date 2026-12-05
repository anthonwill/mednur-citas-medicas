package com.mednur.service;

import com.mednur.dao.CitaDAO;
import com.mednur.dao.ConsultaMedicaDAO;
import com.mednur.dao.ContabilidadDAO;
import com.mednur.dao.MedicoDAO;
import com.mednur.model.CatalogoCosto;
import com.mednur.model.Cita;
import com.mednur.model.ConsultaMedica;
import com.mednur.model.HorarioAtencion;
import com.mednur.model.enums.EstadoCita;
import com.mednur.util.ConexionBD;
import com.mednur.util.SessionManager;

import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/**
 * CitaService — Capa de Servicio principal según diagrama UML MEDNUR.
 * Métodos UML exactos:
 *   + agendarCita(idPaciente, idMedico, fecha, hora, motivo): boolean
 *   + verificarSolapamientoHorario(idMedico, fecha, hora): boolean
 *   + reprogramarCita(idCita, nuevaFecha, nuevaHora): boolean
 *   + cancelarCita(idCita, motivo): boolean
 *   + listarCitasPorFiltros(filtros): List<Cita>
 *
 * Incluye transacciones ACID (commit / rollback) entre Cita, CuentaPorCobrar y ConsultaMedica.
 */
public class CitaService {

    private final CitaDAO citaDAO = new CitaDAO();
    private final MedicoDAO medicoDAO = new MedicoDAO();
    private final ContabilidadDAO contabilidadDAO = new ContabilidadDAO();
    private final ConsultaMedicaDAO consultaDAO = new ConsultaMedicaDAO();

    /**
     * Agenda una cita médica y genera automáticamente su CuentaPorCobrar en una única transacción.
     */
    public boolean agendarCita(int idPaciente, int idMedico, LocalDate fecha, LocalTime hora, String motivo)
            throws SQLException {
        if (fecha == null || hora == null) {
            throw new IllegalArgumentException("La fecha y la hora son obligatorias.");
        }
        if (verificarSolapamientoHorario(idMedico, fecha, hora)) {
            throw new IllegalStateException(
                    "Conflicto de horario: el médico ya tiene una cita activa el " + fecha + " a las " + hora + ".");
        }

        // Buscar horario coincidente (si existe) para enlazar id_horario
        Integer idHorarioCoincidente = buscarHorarioCoincidente(idMedico, fecha, hora);

        ConexionBD bd = ConexionBD.getInstancia();
        try {
            bd.iniciarTransaccion();

            Cita nueva = new Cita();
            nueva.setIdPaciente(idPaciente);
            nueva.setIdMedico(idMedico);
            nueva.setIdHorario(idHorarioCoincidente);
            nueva.setEstado(EstadoCita.PROGRAMADA);
            nueva.setFecha(fecha);
            nueva.setHora(hora);
            nueva.setMotivoConsulta(motivo != null ? motivo.trim() : "");
            int idUsr = SessionManager.getInstancia().getIdUsuario();
            if (idUsr > 0) nueva.setRegistradoPor(idUsr);

            int idCita = citaDAO.insertar(nueva);

            // Generar CuentaPorCobrar (relación UML 1:1 Cita -- CuentaPorCobrar)
            CatalogoCosto costo = contabilidadDAO.buscarCostoParaMedico(idMedico);
            if (costo != null) {
                contabilidadDAO.crearCuentaParaCita(idCita, costo.getIdCosto(), idPaciente, costo.getMontoBase());
            }

            bd.commit();
            return true;
        } catch (SQLException ex) {
            bd.rollback();
            throw ex;
        }
    }

    /**
     * Verifica si el médico ya tiene una cita no cancelada en esa fecha y hora.
     */
    public boolean verificarSolapamientoHorario(int idMedico, LocalDate fecha, LocalTime hora) throws SQLException {
        return citaDAO.existeSolapamiento(idMedico, fecha, hora, null);
    }

    /**
     * Reprograma una cita a una nueva fecha y hora, validando solapamientos.
     */
    public boolean reprogramarCita(int idCita, LocalDate nuevaFecha, LocalTime nuevaHora) throws SQLException {
        Cita actual = citaDAO.buscarPorId(idCita);
        if (actual == null) {
            throw new IllegalArgumentException("No se encontró la cita #" + idCita);
        }
        if (actual.getEstado() == EstadoCita.ATENDIDA) {
            throw new IllegalStateException("No se puede reprogramar una cita que ya fue ATENDIDA.");
        }
        if (citaDAO.existeSolapamiento(actual.getIdMedico(), nuevaFecha, nuevaHora, idCita)) {
            throw new IllegalStateException(
                    "El médico ya tiene otra cita el " + nuevaFecha + " a las " + nuevaHora + ".");
        }
        citaDAO.reprogramar(idCita, nuevaFecha, nuevaHora);
        return true;
    }

    /**
     * Cancela una cita y anula automáticamente su cuenta por cobrar en una transacción.
     */
    public boolean cancelarCita(int idCita, String motivo) throws SQLException {
        Cita actual = citaDAO.buscarPorId(idCita);
        if (actual == null) {
            throw new IllegalArgumentException("No se encontró la cita #" + idCita);
        }
        if (actual.getEstado() == EstadoCita.ATENDIDA) {
            throw new IllegalStateException("No se puede cancelar una cita ya ATENDIDA.");
        }
        if (actual.getEstado() == EstadoCita.CANCELADA) {
            throw new IllegalStateException("La cita ya está CANCELADA.");
        }

        ConexionBD bd = ConexionBD.getInstancia();
        try {
            bd.iniciarTransaccion();
            String motivoFinal = (motivo == null || motivo.isBlank())
                    ? actual.getMotivoConsulta() + " [CANCELADA]"
                    : actual.getMotivoConsulta() + " [Cancelación: " + motivo.trim() + "]";
            citaDAO.actualizarEstadoYMotivo(idCita, EstadoCita.CANCELADA, motivoFinal);
            contabilidadDAO.anularCuentaPorCita(idCita);
            bd.commit();
            return true;
        } catch (SQLException ex) {
            bd.rollback();
            throw ex;
        }
    }

    /**
     * Lista citas aplicando filtros dinámicos.
     */
    public List<Cita> listarCitasPorFiltros(Map<String, Object> filtros) throws SQLException {
        return citaDAO.listarPorFiltros(filtros);
    }

    public boolean confirmarCita(int idCita) throws SQLException {
        Cita actual = citaDAO.buscarPorId(idCita);
        if (actual == null) throw new IllegalArgumentException("Cita no encontrada.");
        if (actual.getEstado() != EstadoCita.PROGRAMADA) {
            throw new IllegalStateException("Solo se pueden confirmar citas en estado PROGRAMADA.");
        }
        citaDAO.actualizarEstado(idCita, EstadoCita.CONFIRMADA);
        return true;
    }

    public boolean marcarNoAsistio(int idCita) throws SQLException {
        Cita actual = citaDAO.buscarPorId(idCita);
        if (actual == null) throw new IllegalArgumentException("Cita no encontrada.");
        if (actual.getEstado() == EstadoCita.ATENDIDA || actual.getEstado() == EstadoCita.CANCELADA) {
            throw new IllegalStateException("No se puede marcar NO_ASISTIO para una cita " + actual.getEstado());
        }
        ConexionBD bd = ConexionBD.getInstancia();
        try {
            bd.iniciarTransaccion();
            citaDAO.actualizarEstado(idCita, EstadoCita.NO_ASISTIO);
            contabilidadDAO.anularCuentaPorCita(idCita);
            bd.commit();
            return true;
        } catch (SQLException ex) {
            bd.rollback();
            throw ex;
        }
    }

    /**
     * Registra la atención médica (ConsultaMedica) vinculada a HistoriaClinica y marca la Cita como ATENDIDA.
     */
    public ConsultaMedica atenderCita(int idCita, String sintomas, String diagnostico,
                                       String tratamiento, String observaciones) throws SQLException {
        Cita cita = citaDAO.buscarPorId(idCita);
        if (cita == null) throw new IllegalArgumentException("Cita no encontrada.");
        if (cita.getEstado() == EstadoCita.CANCELADA || cita.getEstado() == EstadoCita.NO_ASISTIO) {
            throw new IllegalStateException("No se puede atender una cita con estado " + cita.getEstado());
        }
        if (consultaDAO.buscarPorCita(idCita) != null) {
            throw new IllegalStateException("Esta cita ya tiene una consulta médica registrada.");
        }
        if (sintomas == null || sintomas.isBlank() || diagnostico == null || diagnostico.isBlank()) {
            throw new IllegalArgumentException("Síntomas y diagnóstico son obligatorios.");
        }

        ConexionBD bd = ConexionBD.getInstancia();
        try {
            bd.iniciarTransaccion();
            int idHistoria = consultaDAO.obtenerOCrearHistoriaId(cita.getIdPaciente());
            ConsultaMedica cm = new ConsultaMedica();
            cm.setIdCita(idCita);
            cm.setIdHistoriaClinica(idHistoria);
            cm.setSintomas(sintomas.trim());
            cm.setDiagnostico(diagnostico.trim());
            cm.setTratamientoRecetado(tratamiento != null ? tratamiento.trim() : "");
            cm.setObservaciones(observaciones != null ? observaciones.trim() : "");
            consultaDAO.insertar(cm);
            citaDAO.actualizarEstado(idCita, EstadoCita.ATENDIDA);
            bd.commit();
            return cm;
        } catch (SQLException ex) {
            bd.rollback();
            throw ex;
        }
    }

    private Integer buscarHorarioCoincidente(int idMedico, LocalDate fecha, LocalTime hora) throws SQLException {
        String diaEs = traducirDia(fecha.getDayOfWeek());
        List<HorarioAtencion> horarios = medicoDAO.listarHorariosPorMedico(idMedico);
        for (HorarioAtencion h : horarios) {
            if (h.getDiaSemana().equalsIgnoreCase(diaEs) && h.esHorarioValido(hora)) {
                return h.getIdHorario();
            }
        }
        return null;
    }

    private String traducirDia(DayOfWeek d) {
        switch (d) {
            case MONDAY:    return "LUNES";
            case TUESDAY:   return "MARTES";
            case WEDNESDAY: return "MIERCOLES";
            case THURSDAY:  return "JUEVES";
            case FRIDAY:    return "VIERNES";
            case SATURDAY:  return "SABADO";
            default:        return "DOMINGO";
        }
    }
}
