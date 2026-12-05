package com.mednur.ui.panels;

import com.mednur.dao.ConsultaMedicaDAO;
import com.mednur.dao.MedicoDAO;
import com.mednur.dao.PacienteDAO;
import com.mednur.model.Cita;
import com.mednur.model.ConsultaMedica;
import com.mednur.model.Medico;
import com.mednur.model.Paciente;
import com.mednur.model.enums.RolUsuario;
import com.mednur.service.CitaService;
import com.mednur.ui.UITheme;
import com.mednur.util.SessionManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * CitasPanel — Gestión integral de Citas Médicas y Atención de Consultas (CitaService).
 */
public class CitasPanel extends JPanel {

    private final CitaService citaService = new CitaService();
    private final PacienteDAO pacienteDAO = new PacienteDAO();
    private final MedicoDAO medicoDAO = new MedicoDAO();
    private final ConsultaMedicaDAO consultaDAO = new ConsultaMedicaDAO();
    private final Runnable onDataChanged;

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Fecha", "Hora", "Estado", "Paciente", "CI", "Médico", "Especialidad", "Consultorio", "Motivo"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabla = new JTable(modelo);
    private final JComboBox<String> cmbEstado = new JComboBox<>(
            new String[]{"TODOS", "PROGRAMADA", "CONFIRMADA", "ATENDIDA", "CANCELADA", "NO_ASISTIO"});
    private final JTextField txtBuscar = new JTextField(16);

    public CitasPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(8, 8));
        setBackground(UITheme.BG_LIGHT);
        setBorder(new EmptyBorder(8, 12, 12, 12));

        add(UITheme.crearEncabezadoPanel("Agenda de Citas Médicas y Consultas",
                "Control de solapamiento de horarios, generación automática de CuentaPorCobrar y atención médica"), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 6));
        toolbar.setBackground(Color.WHITE);
        toolbar.add(new JLabel("Estado:"));
        toolbar.add(cmbEstado);
        toolbar.add(new JLabel("Buscar:"));
        toolbar.add(txtBuscar);

        JButton btnFiltrar = UITheme.crearBoton("Filtrar", UITheme.PRIMARY);
        btnFiltrar.addActionListener(e -> cargarTabla());
        toolbar.add(btnFiltrar);

        RolUsuario rol = SessionManager.getInstancia().getUsuarioActivo().getRol();

        if (rol == RolUsuario.ADMINISTRADOR || rol == RolUsuario.RECEPCION) {
            JButton btnAgendar = UITheme.crearBoton("+ Agendar Cita", UITheme.SUCCESS);
            btnAgendar.addActionListener(e -> abrirDialogoAgendar());
            toolbar.add(btnAgendar);

            JButton btnConfirmar = UITheme.crearBoton("Confirmar", UITheme.ACCENT);
            btnConfirmar.addActionListener(e -> confirmarSeleccionada());
            toolbar.add(btnConfirmar);

            JButton btnReprog = UITheme.crearBoton("Reprogramar", UITheme.PRIMARY_LIGHT);
            btnReprog.addActionListener(e -> reprogramarSeleccionada());
            toolbar.add(btnReprog);

            JButton btnCancelar = UITheme.crearBoton("Cancelar Cita", UITheme.DANGER);
            btnCancelar.addActionListener(e -> cancelarSeleccionada());
            toolbar.add(btnCancelar);

            JButton btnNoAsist = UITheme.crearBoton("No Asistió", UITheme.WARNING);
            btnNoAsist.addActionListener(e -> marcarNoAsistio());
            toolbar.add(btnNoAsist);
        }

        if (rol == RolUsuario.ADMINISTRADOR || rol == RolUsuario.MEDICO) {
            JButton btnAtender = UITheme.crearBoton("Atender / Consulta", new Color(111, 66, 193));
            btnAtender.addActionListener(e -> atenderSeleccionada());
            toolbar.add(btnAtender);
        }

        JButton btnReceta = UITheme.crearBoton("Ver Consulta / Receta", UITheme.TEXT_DARK);
        btnReceta.addActionListener(e -> verConsultaReceta());
        toolbar.add(btnReceta);

        UITheme.estilizarTabla(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel center = new JPanel(new BorderLayout(0, 6));
        center.setBackground(UITheme.BG_LIGHT);
        center.add(toolbar, BorderLayout.NORTH);
        center.add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        cargarTabla();
    }

    public void cargarTabla() {
        try {
            modelo.setRowCount(0);
            Map<String, Object> filtros = new HashMap<>();
            filtros.put("estado", cmbEstado.getSelectedItem());
            if (!txtBuscar.getText().isBlank()) filtros.put("texto", txtBuscar.getText().trim());

            // Si el usuario es MEDICO y está vinculado a id_persona, filtrar por su agenda
            var usr = SessionManager.getInstancia().getUsuarioActivo();
            if (usr.getRol() == RolUsuario.MEDICO && usr.getIdPersona() != null) {
                filtros.put("idMedico", usr.getIdPersona());
            }

            List<Cita> citas = citaService.listarCitasPorFiltros(filtros);
            for (Cita c : citas) {
                modelo.addRow(new Object[]{
                        c.getIdCita(),
                        c.getFecha(),
                        c.getHora(),
                        c.getEstado().name(),
                        c.getNombrePaciente(),
                        c.getCiPaciente(),
                        c.getNombreMedico(),
                        c.getNombreEspecialidad(),
                        c.getConsultorio(),
                        c.getMotivoConsulta()
                });
            }
        } catch (Exception ex) {
            UITheme.mostrarError(this, "Error al cargar citas.", ex);
        }
    }

    private Integer getIdSeleccionado() {
        int row = tabla.getSelectedRow();
        if (row < 0) {
            UITheme.mostrarInfo(this, "Seleccione una cita de la tabla.");
            return null;
        }
        return (Integer) modelo.getValueAt(tabla.convertRowIndexToModel(row), 0);
    }

    private void abrirDialogoAgendar() {
        try {
            List<Paciente> pacientes = pacienteDAO.listarActivos();
            List<Medico> medicos = medicoDAO.listarActivos();

            JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this),
                    "Agendar Nueva Cita Médica", Dialog.ModalityType.APPLICATION_MODAL);
            dlg.setSize(500, 340);
            dlg.setLocationRelativeTo(this);

            JPanel form = new JPanel(new GridLayout(5, 2, 8, 10));
            form.setBorder(new EmptyBorder(16, 18, 12, 18));

            JComboBox<Paciente> cmbPac = new JComboBox<>(pacientes.toArray(new Paciente[0]));
            JComboBox<Medico> cmbMed = new JComboBox<>(medicos.toArray(new Medico[0]));
            JTextField txtFecha = new JTextField(LocalDate.now().plusDays(1).toString());
            JTextField txtHora  = new JTextField("09:00");
            JTextField txtMotivo = new JTextField();

            form.add(new JLabel("Paciente (*):")); form.add(cmbPac);
            form.add(new JLabel("Médico (*):")); form.add(cmbMed);
            form.add(new JLabel("Fecha (YYYY-MM-DD):")); form.add(txtFecha);
            form.add(new JLabel("Hora (HH:MM):")); form.add(txtHora);
            form.add(new JLabel("Motivo de Consulta:")); form.add(txtMotivo);

            JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton btnGuardar = UITheme.crearBoton("Agendar Cita", UITheme.SUCCESS);
            JButton btnCancel = UITheme.crearBoton("Cancelar", UITheme.TEXT_MUTED);
            btnCancel.addActionListener(e -> dlg.dispose());

            btnGuardar.addActionListener(e -> {
                try {
                    Paciente pac = (Paciente) cmbPac.getSelectedItem();
                    Medico med = (Medico) cmbMed.getSelectedItem();
                    LocalDate fecha = LocalDate.parse(txtFecha.getText().trim());
                    LocalTime hora = LocalTime.parse(txtHora.getText().trim());
                    citaService.agendarCita(pac.getIdPersona(), med.getIdPersona(), fecha, hora, txtMotivo.getText());
                    dlg.dispose();
                    cargarTabla();
                    notificarCambio();
                    UITheme.mostrarInfo(this, "Cita agendada y Cuenta por Cobrar generada automáticamente.");
                } catch (Exception ex) {
                    UITheme.mostrarError(dlg, "No se pudo agendar la cita.", ex);
                }
            });

            btns.add(btnCancel);
            btns.add(btnGuardar);
            dlg.setLayout(new BorderLayout());
            dlg.add(form, BorderLayout.CENTER);
            dlg.add(btns, BorderLayout.SOUTH);
            dlg.setVisible(true);
        } catch (Exception ex) {
            UITheme.mostrarError(this, "Error al abrir formulario de citas.", ex);
        }
    }

    private void confirmarSeleccionada() {
        Integer id = getIdSeleccionado();
        if (id == null) return;
        try {
            citaService.confirmarCita(id);
            cargarTabla();
            notificarCambio();
            UITheme.mostrarInfo(this, "Cita #" + id + " confirmada.");
        } catch (Exception ex) {
            UITheme.mostrarError(this, "No se pudo confirmar la cita.", ex);
        }
    }

    private void reprogramarSeleccionada() {
        Integer id = getIdSeleccionado();
        if (id == null) return;
        JTextField txtFecha = new JTextField(LocalDate.now().plusDays(2).toString());
        JTextField txtHora  = new JTextField("10:00");
        JPanel p = new JPanel(new GridLayout(2, 2, 6, 6));
        p.add(new JLabel("Nueva Fecha (YYYY-MM-DD):")); p.add(txtFecha);
        p.add(new JLabel("Nueva Hora (HH:MM):")); p.add(txtHora);
        int res = JOptionPane.showConfirmDialog(this, p, "Reprogramar Cita #" + id, JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                citaService.reprogramarCita(id, LocalDate.parse(txtFecha.getText().trim()),
                        LocalTime.parse(txtHora.getText().trim()));
                cargarTabla();
                notificarCambio();
                UITheme.mostrarInfo(this, "Cita #" + id + " reprogramada.");
            } catch (Exception ex) {
                UITheme.mostrarError(this, "No se pudo reprogramar la cita.", ex);
            }
        }
    }

    private void cancelarSeleccionada() {
        Integer id = getIdSeleccionado();
        if (id == null) return;
        String motivo = JOptionPane.showInputDialog(this, "Motivo de cancelación de la cita #" + id + ":");
        if (motivo == null) return;
        try {
            citaService.cancelarCita(id, motivo);
            cargarTabla();
            notificarCambio();
            UITheme.mostrarInfo(this, "Cita #" + id + " cancelada y cuenta por cobrar anulada.");
        } catch (Exception ex) {
            UITheme.mostrarError(this, "No se pudo cancelar la cita.", ex);
        }
    }

    private void marcarNoAsistio() {
        Integer id = getIdSeleccionado();
        if (id == null) return;
        int conf = JOptionPane.showConfirmDialog(this, "¿Marcar la cita #" + id + " como NO ASISTIÓ?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (conf != JOptionPane.YES_OPTION) return;
        try {
            citaService.marcarNoAsistio(id);
            cargarTabla();
            notificarCambio();
            UITheme.mostrarInfo(this, "Cita #" + id + " marcada como NO_ASISTIO.");
        } catch (Exception ex) {
            UITheme.mostrarError(this, "No se pudo actualizar la cita.", ex);
        }
    }

    private void atenderSeleccionada() {
        Integer id = getIdSeleccionado();
        if (id == null) return;

        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this),
                "Atender Cita #" + id + " — Registro de Consulta Médica", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(520, 440);
        dlg.setLocationRelativeTo(this);

        JPanel p = new JPanel(new GridLayout(4, 1, 6, 6));
        p.setBorder(new EmptyBorder(12, 16, 12, 16));
        JTextArea txtSintomas = new JTextArea(3, 40);
        JTextArea txtDiag     = new JTextArea(3, 40);
        JTextArea txtTrat     = new JTextArea(3, 40);
        JTextArea txtObs      = new JTextArea(2, 40);
        p.add(envolver("Síntomas (*):", txtSintomas));
        p.add(envolver("Diagnóstico (*):", txtDiag));
        p.add(envolver("Tratamiento Recetado:", txtTrat));
        p.add(envolver("Observaciones:", txtObs));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnGuardar = UITheme.crearBoton("Registrar Atención", UITheme.SUCCESS);
        JButton btnCancel = UITheme.crearBoton("Cancelar", UITheme.TEXT_MUTED);
        btnCancel.addActionListener(e -> dlg.dispose());

        btnGuardar.addActionListener(e -> {
            try {
                ConsultaMedica cm = citaService.atenderCita(id,
                        txtSintomas.getText(), txtDiag.getText(), txtTrat.getText(), txtObs.getText());
                dlg.dispose();
                cargarTabla();
                notificarCambio();
                JOptionPane.showMessageDialog(this, cm.emitirReceta(),
                        "Atención Registrada — Receta Emitida", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                UITheme.mostrarError(dlg, "No se pudo registrar la consulta médica.", ex);
            }
        });
        btns.add(btnCancel);
        btns.add(btnGuardar);

        dlg.setLayout(new BorderLayout());
        dlg.add(p, BorderLayout.CENTER);
        dlg.add(btns, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void verConsultaReceta() {
        Integer id = getIdSeleccionado();
        if (id == null) return;
        try {
            ConsultaMedica cm = consultaDAO.buscarPorCita(id);
            if (cm == null) {
                UITheme.mostrarInfo(this, "La cita #" + id + " aún no tiene una consulta médica registrada.");
                return;
            }
            String detalle = "CONSULTA MÉDICA #" + cm.getIdConsulta() + " (Cita #" + cm.getIdCita() + ")\n"
                    + "Paciente: " + cm.getNombrePaciente() + "\n"
                    + "Médico: " + cm.getNombreMedico() + "\n"
                    + "Fecha atención: " + cm.getFechaAtencion() + "\n\n"
                    + "Síntomas: " + cm.getSintomas() + "\n"
                    + "Diagnóstico: " + cm.getDiagnostico() + "\n"
                    + "Tratamiento: " + cm.getTratamientoRecetado() + "\n"
                    + "Observaciones: " + cm.getObservaciones() + "\n\n"
                    + "----------------------------------------\n"
                    + cm.emitirReceta();
            JTextArea area = new JTextArea(detalle, 15, 50);
            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            JOptionPane.showMessageDialog(this, new JScrollPane(area),
                    "Detalle de Consulta y Receta", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            UITheme.mostrarError(this, "Error al consultar la atención médica.", ex);
        }
    }

    private JPanel envolver(String label, JTextArea area) {
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        JPanel box = new JPanel(new BorderLayout(4, 2));
        box.add(new JLabel(label), BorderLayout.NORTH);
        box.add(new JScrollPane(area), BorderLayout.CENTER);
        return box;
    }

    private void notificarCambio() {
        if (onDataChanged != null) onDataChanged.run();
    }
}
