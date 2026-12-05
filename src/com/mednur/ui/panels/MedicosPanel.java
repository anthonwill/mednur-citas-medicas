package com.mednur.ui.panels;

import com.mednur.dao.EspecialidadDAO;
import com.mednur.dao.MedicoDAO;
import com.mednur.model.Especialidad;
import com.mednur.model.HorarioAtencion;
import com.mednur.model.Medico;
import com.mednur.ui.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * MedicosPanel — Gestión CRUD de Médicos, Especialidades y Horarios de Atención.
 */
public class MedicosPanel extends JPanel {

    private final MedicoDAO medicoDAO = new MedicoDAO();
    private final EspecialidadDAO especialidadDAO = new EspecialidadDAO();
    private final Runnable onDataChanged;
    private final boolean soloLectura;

    private final DefaultTableModel modeloMedicos = new DefaultTableModel(
            new String[]{"ID", "Matrícula", "Nombre Completo", "CI", "Especialidad", "Consultorio", "Teléfono", "Estado"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tablaMedicos = new JTable(modeloMedicos);

    private final DefaultTableModel modeloHorarios = new DefaultTableModel(
            new String[]{"ID", "Día", "Hora Inicio", "Hora Fin", "Duración (min)"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tablaHorarios = new JTable(modeloHorarios);

    public MedicosPanel(Runnable onDataChanged, boolean soloLectura) {
        this.onDataChanged = onDataChanged;
        this.soloLectura = soloLectura;
        setLayout(new BorderLayout(8, 8));
        setBackground(UITheme.BG_LIGHT);
        setBorder(new EmptyBorder(8, 12, 12, 12));

        add(UITheme.crearEncabezadoPanel("Gestión de Médicos, Especialidades y Horarios de Atención",
                "Relaciones UML: Medico N->1 Especialidad y Medico 1 *-- 1..* HorarioAtencion"), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        toolbar.setBackground(Color.WHITE);
        JButton btnRefrescar = UITheme.crearBoton("Refrescar", UITheme.PRIMARY);
        btnRefrescar.addActionListener(e -> cargarMedicos());
        toolbar.add(btnRefrescar);

        if (!soloLectura) {
            JButton btnNuevo = UITheme.crearBoton("+ Nuevo Médico", UITheme.SUCCESS);
            btnNuevo.addActionListener(e -> abrirFormularioMedico(null));
            toolbar.add(btnNuevo);

            JButton btnEditar = UITheme.crearBoton("Editar Médico", UITheme.ACCENT);
            btnEditar.addActionListener(e -> editarMedicoSeleccionado());
            toolbar.add(btnEditar);

            JButton btnEstado = UITheme.crearBoton("Activar / Inactivar", UITheme.WARNING);
            btnEstado.addActionListener(e -> cambiarEstadoMedico());
            toolbar.add(btnEstado);

            JButton btnEspec = UITheme.crearBoton("+ Nueva Especialidad", UITheme.PRIMARY_LIGHT);
            btnEspec.addActionListener(e -> agregarEspecialidad());
            toolbar.add(btnEspec);
        }

        UITheme.estilizarTabla(tablaMedicos);
        tablaMedicos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaMedicos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) cargarHorariosDelSeleccionado();
        });

        UITheme.estilizarTabla(tablaHorarios);
        tablaHorarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Panel inferior: Horarios del médico seleccionado
        JPanel panelHorarios = new JPanel(new BorderLayout(4, 4));
        panelHorarios.setBackground(UITheme.BG_LIGHT);
        JPanel hdrHor = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        hdrHor.setBackground(UITheme.BG_LIGHT);
        JLabel lblH = new JLabel("Horarios de Atención del Médico Seleccionado:");
        lblH.setFont(UITheme.FONT_SUBTITLE);
        lblH.setForeground(UITheme.PRIMARY);
        hdrHor.add(lblH);

        if (!soloLectura) {
            JButton btnAddHor = UITheme.crearBoton("+ Agregar Horario", UITheme.SUCCESS);
            btnAddHor.addActionListener(e -> agregarHorario());
            hdrHor.add(btnAddHor);

            JButton btnDelHor = UITheme.crearBoton("Eliminar Horario", UITheme.DANGER);
            btnDelHor.addActionListener(e -> eliminarHorario());
            hdrHor.add(btnDelHor);
        }

        panelHorarios.add(hdrHor, BorderLayout.NORTH);
        panelHorarios.add(new JScrollPane(tablaHorarios), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tablaMedicos), panelHorarios);
        split.setResizeWeight(0.62);

        JPanel center = new JPanel(new BorderLayout(0, 6));
        center.setBackground(UITheme.BG_LIGHT);
        center.add(toolbar, BorderLayout.NORTH);
        center.add(split, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        cargarMedicos();
    }

    public void cargarMedicos() {
        try {
            modeloMedicos.setRowCount(0);
            List<Medico> lista = medicoDAO.listarTodos();
            for (Medico m : lista) {
                modeloMedicos.addRow(new Object[]{
                        m.getIdPersona(),
                        m.getMatriculaProfesional(),
                        m.getNombreCompleto(),
                        m.getDocumentoIdentidad(),
                        m.getNombreEspecialidad(),
                        m.getConsultorio(),
                        m.getTelefono(),
                        m.isActivo() ? "ACTIVO" : "INACTIVO"
                });
            }
            modeloHorarios.setRowCount(0);
        } catch (Exception ex) {
            UITheme.mostrarError(this, "Error al cargar médicos.", ex);
        }
    }

    private Integer getIdMedicoSeleccionado() {
        int row = tablaMedicos.getSelectedRow();
        if (row < 0) return null;
        return (Integer) modeloMedicos.getValueAt(tablaMedicos.convertRowIndexToModel(row), 0);
    }

    private void cargarHorariosDelSeleccionado() {
        modeloHorarios.setRowCount(0);
        Integer idMed = getIdMedicoSeleccionado();
        if (idMed == null) return;
        try {
            for (HorarioAtencion h : medicoDAO.listarHorariosPorMedico(idMed)) {
                modeloHorarios.addRow(new Object[]{
                        h.getIdHorario(), h.getDiaSemana(), h.getHoraInicio(), h.getHoraFin(), h.getDuracionCitaMin()
                });
            }
        } catch (Exception ex) {
            UITheme.mostrarError(this, "Error al cargar horarios.", ex);
        }
    }

    private void editarMedicoSeleccionado() {
        Integer id = getIdMedicoSeleccionado();
        if (id == null) { UITheme.mostrarInfo(this, "Seleccione un médico."); return; }
        try {
            Medico m = medicoDAO.buscarPorId(id);
            if (m != null) abrirFormularioMedico(m);
        } catch (Exception ex) {
            UITheme.mostrarError(this, "Error al obtener médico.", ex);
        }
    }

    private void cambiarEstadoMedico() {
        Integer id = getIdMedicoSeleccionado();
        if (id == null) { UITheme.mostrarInfo(this, "Seleccione un médico."); return; }
        try {
            Medico m = medicoDAO.buscarPorId(id);
            if (m == null) return;
            medicoDAO.cambiarEstado(id, !m.isActivo());
            cargarMedicos();
            if (onDataChanged != null) onDataChanged.run();
        } catch (Exception ex) {
            UITheme.mostrarError(this, "Error al cambiar estado del médico.", ex);
        }
    }

    private void abrirFormularioMedico(Medico existente) {
        try {
            List<Especialidad> especialidades = especialidadDAO.listarActivas();
            JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this),
                    existente == null ? "Registrar Nuevo Médico" : "Editar Médico",
                    Dialog.ModalityType.APPLICATION_MODAL);
            dlg.setSize(460, 440);
            dlg.setLocationRelativeTo(this);

            JPanel form = new JPanel(new GridLayout(10, 2, 8, 8));
            form.setBorder(new EmptyBorder(14, 18, 12, 18));

            JTextField txtCI        = new JTextField(existente != null ? existente.getDocumentoIdentidad() : "");
            JTextField txtNombres   = new JTextField(existente != null ? existente.getNombres() : "");
            JTextField txtApellidos = new JTextField(existente != null ? existente.getApellidos() : "");
            JTextField txtFechaNac  = new JTextField(existente != null && existente.getFechaNacimiento() != null
                    ? existente.getFechaNacimiento().toString() : "1982-05-10");
            JComboBox<String> cmbGenero = new JComboBox<>(new String[]{"M", "F", "O"});
            if (existente != null && existente.getGenero() != null) cmbGenero.setSelectedItem(existente.getGenero());
            JTextField txtTel       = new JTextField(existente != null ? existente.getTelefono() : "");
            JTextField txtEmail     = new JTextField(existente != null ? existente.getEmail() : "");
            JTextField txtMat       = new JTextField(existente != null ? existente.getMatriculaProfesional() : "REG-SCZ-MED-");
            JTextField txtCons      = new JTextField(existente != null ? existente.getConsultorio() : "Consultorio 302");
            JComboBox<Especialidad> cmbEsp = new JComboBox<>(especialidades.toArray(new Especialidad[0]));
            if (existente != null) {
                for (Especialidad e : especialidades) {
                    if (e.getIdEspecialidad() == existente.getIdEspecialidad()) cmbEsp.setSelectedItem(e);
                }
            }

            form.add(new JLabel("CI / Documento (*):")); form.add(txtCI);
            form.add(new JLabel("Nombres (*):")); form.add(txtNombres);
            form.add(new JLabel("Apellidos (*):")); form.add(txtApellidos);
            form.add(new JLabel("Fecha Nac. (YYYY-MM-DD):")); form.add(txtFechaNac);
            form.add(new JLabel("Género:")); form.add(cmbGenero);
            form.add(new JLabel("Teléfono:")); form.add(txtTel);
            form.add(new JLabel("Email:")); form.add(txtEmail);
            form.add(new JLabel("Matrícula Profesional (*):")); form.add(txtMat);
            form.add(new JLabel("Consultorio:")); form.add(txtCons);
            form.add(new JLabel("Especialidad (*):")); form.add(cmbEsp);

            JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton btnGuardar = UITheme.crearBoton("Guardar", UITheme.SUCCESS);
            JButton btnCancelar = UITheme.crearBoton("Cancelar", UITheme.TEXT_MUTED);
            btnCancelar.addActionListener(e -> dlg.dispose());

            btnGuardar.addActionListener(e -> {
                try {
                    Medico m = (existente != null) ? existente : new Medico();
                    m.setDocumentoIdentidad(txtCI.getText().trim());
                    m.setNombres(txtNombres.getText().trim());
                    m.setApellidos(txtApellidos.getText().trim());
                    m.setFechaNacimiento(txtFechaNac.getText().isBlank() ? null : LocalDate.parse(txtFechaNac.getText().trim()));
                    m.setGenero((String) cmbGenero.getSelectedItem());
                    m.setTelefono(txtTel.getText().trim());
                    m.setEmail(txtEmail.getText().trim());
                    m.setMatriculaProfesional(txtMat.getText().trim());
                    m.setConsultorio(txtCons.getText().trim());
                    Especialidad esp = (Especialidad) cmbEsp.getSelectedItem();
                    m.setIdEspecialidad(esp.getIdEspecialidad());
                    if (existente == null) {
                        m.setActivo(true);
                        medicoDAO.insertar(m);
                    } else {
                        medicoDAO.actualizar(m);
                    }
                    dlg.dispose();
                    cargarMedicos();
                    if (onDataChanged != null) onDataChanged.run();
                    UITheme.mostrarInfo(this, "Médico guardado exitosamente.");
                } catch (Exception ex) {
                    UITheme.mostrarError(dlg, "No se pudo guardar el médico.", ex);
                }
            });

            btns.add(btnCancelar);
            btns.add(btnGuardar);
            dlg.setLayout(new BorderLayout());
            dlg.add(form, BorderLayout.CENTER);
            dlg.add(btns, BorderLayout.SOUTH);
            dlg.setVisible(true);
        } catch (Exception ex) {
            UITheme.mostrarError(this, "Error al abrir formulario de médico.", ex);
        }
    }

    private void agregarEspecialidad() {
        String nombre = JOptionPane.showInputDialog(this, "Nombre de la nueva especialidad médica:");
        if (nombre == null || nombre.isBlank()) return;
        String desc = JOptionPane.showInputDialog(this, "Descripción breve:");
        try {
            especialidadDAO.insertar(new Especialidad(0, nombre.trim(), desc != null ? desc.trim() : "", true));
            UITheme.mostrarInfo(this, "Especialidad '" + nombre.trim() + "' registrada.");
        } catch (Exception ex) {
            UITheme.mostrarError(this, "No se pudo registrar la especialidad.", ex);
        }
    }

    private void agregarHorario() {
        Integer idMed = getIdMedicoSeleccionado();
        if (idMed == null) { UITheme.mostrarInfo(this, "Seleccione primero un médico."); return; }

        JComboBox<String> cmbDia = new JComboBox<>(new String[]{"LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO"});
        JTextField txtIni = new JTextField("08:00");
        JTextField txtFin = new JTextField("12:00");
        JTextField txtDur = new JTextField("30");

        JPanel p = new JPanel(new GridLayout(4, 2, 6, 6));
        p.add(new JLabel("Día de la semana:")); p.add(cmbDia);
        p.add(new JLabel("Hora Inicio (HH:MM):")); p.add(txtIni);
        p.add(new JLabel("Hora Fin (HH:MM):")); p.add(txtFin);
        p.add(new JLabel("Duración cita (min):")); p.add(txtDur);

        int res = JOptionPane.showConfirmDialog(this, p, "Agregar Horario de Atención", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                HorarioAtencion h = new HorarioAtencion(0, idMed, (String) cmbDia.getSelectedItem(),
                        LocalTime.parse(txtIni.getText().trim()),
                        LocalTime.parse(txtFin.getText().trim()),
                        Integer.parseInt(txtDur.getText().trim()), true);
                medicoDAO.insertarHorario(h);
                cargarHorariosDelSeleccionado();
            } catch (Exception ex) {
                UITheme.mostrarError(this, "Datos de horario inválidos.", ex);
            }
        }
    }

    private void eliminarHorario() {
        int row = tablaHorarios.getSelectedRow();
        if (row < 0) { UITheme.mostrarInfo(this, "Seleccione un horario a eliminar."); return; }
        int idHor = (Integer) modeloHorarios.getValueAt(tablaHorarios.convertRowIndexToModel(row), 0);
        try {
            medicoDAO.eliminarHorario(idHor);
            cargarHorariosDelSeleccionado();
        } catch (Exception ex) {
            UITheme.mostrarError(this, "No se pudo eliminar el horario.", ex);
        }
    }
}
