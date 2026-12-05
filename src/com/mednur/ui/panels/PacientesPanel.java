package com.mednur.ui.panels;

import com.mednur.dao.ConsultaMedicaDAO;
import com.mednur.dao.PacienteDAO;
import com.mednur.model.HistoriaClinica;
import com.mednur.model.Paciente;
import com.mednur.ui.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * PacientesPanel — Gestión CRUD de Pacientes e Historia Clínica (BCNF).
 */
public class PacientesPanel extends JPanel {

    private final PacienteDAO pacienteDAO = new PacienteDAO();
    private final ConsultaMedicaDAO consultaDAO = new ConsultaMedicaDAO();
    private final Runnable onDataChanged;
    private final boolean soloLectura;

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Historia Clínica", "CI", "Nombre Completo", "Edad", "Sexo", "Teléfono", "Seguro Médico", "Estado"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabla = new JTable(modelo);
    private final JTextField txtBuscar = new JTextField(20);
    private final JComboBox<String> cmbEstado = new JComboBox<>(new String[]{"TODOS", "ACTIVOS", "INACTIVOS"});

    public PacientesPanel(Runnable onDataChanged, boolean soloLectura) {
        this.onDataChanged = onDataChanged;
        this.soloLectura = soloLectura;
        setLayout(new BorderLayout(8, 8));
        setBackground(UITheme.BG_LIGHT);
        setBorder(new EmptyBorder(8, 12, 12, 12));

        add(UITheme.crearEncabezadoPanel("Gestión de Pacientes e Historias Clínicas",
                "Herencia Persona -> Paciente y relación 1:1 con HistoriaClinica (BCNF)"), BorderLayout.NORTH);

        // Barra de filtros y acciones
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        toolbar.setBackground(Color.WHITE);
        toolbar.add(new JLabel("Buscar (Nombre/CI/HC):"));
        toolbar.add(txtBuscar);
        toolbar.add(new JLabel("Estado:"));
        toolbar.add(cmbEstado);

        JButton btnBuscar = UITheme.crearBoton("Buscar", UITheme.PRIMARY);
        btnBuscar.addActionListener(e -> cargarTabla());
        toolbar.add(btnBuscar);

        if (!soloLectura) {
            JButton btnNuevo = UITheme.crearBoton("+ Nuevo Paciente", UITheme.SUCCESS);
            btnNuevo.addActionListener(e -> abrirFormulario(null));
            toolbar.add(btnNuevo);

            JButton btnEditar = UITheme.crearBoton("Editar", UITheme.ACCENT);
            btnEditar.addActionListener(e -> editarSeleccionado());
            toolbar.add(btnEditar);

            JButton btnEstado = UITheme.crearBoton("Activar / Inactivar", UITheme.WARNING);
            btnEstado.addActionListener(e -> cambiarEstadoSeleccionado());
            toolbar.add(btnEstado);
        }

        JButton btnHistoria = UITheme.crearBoton("Historia Clínica", UITheme.PRIMARY_LIGHT);
        btnHistoria.addActionListener(e -> abrirHistoriaClinica());
        toolbar.add(btnHistoria);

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
            String texto = txtBuscar.getText().trim();
            String filtroEstado = (String) cmbEstado.getSelectedItem();
            List<Paciente> lista;
            if (!texto.isEmpty()) {
                lista = pacienteDAO.buscarPorCriterio(texto);
            } else if ("ACTIVOS".equals(filtroEstado)) {
                lista = pacienteDAO.listarActivos();
            } else if ("INACTIVOS".equals(filtroEstado)) {
                lista = pacienteDAO.listarInactivos();
            } else {
                lista = pacienteDAO.listarTodos();
            }

            for (Paciente p : lista) {
                modelo.addRow(new Object[]{
                        p.getIdPersona(),
                        p.getNumeroHistoriaClinica(),
                        p.getDocumentoIdentidad(),
                        p.getNombreCompleto(),
                        p.calcularEdad(),
                        p.getGenero(),
                        p.getTelefono(),
                        p.getSeguroMedico() != null ? p.getSeguroMedico() : "Particular",
                        p.isActivo() ? "ACTIVO" : "INACTIVO"
                });
            }
        } catch (Exception ex) {
            UITheme.mostrarError(this, "Error al cargar pacientes.", ex);
        }
    }

    private Integer getIdSeleccionado() {
        int row = tabla.getSelectedRow();
        if (row < 0) {
            UITheme.mostrarInfo(this, "Seleccione un paciente de la tabla.");
            return null;
        }
        int modelRow = tabla.convertRowIndexToModel(row);
        return (Integer) modelo.getValueAt(modelRow, 0);
    }

    private void editarSeleccionado() {
        Integer id = getIdSeleccionado();
        if (id == null) return;
        try {
            Paciente p = pacienteDAO.buscarPorId(id);
            if (p != null) abrirFormulario(p);
        } catch (Exception ex) {
            UITheme.mostrarError(this, "Error al obtener datos del paciente.", ex);
        }
    }

    private void cambiarEstadoSeleccionado() {
        Integer id = getIdSeleccionado();
        if (id == null) return;
        try {
            Paciente p = pacienteDAO.buscarPorId(id);
            if (p == null) return;
            boolean nuevo = !p.isActivo();
            pacienteDAO.cambiarEstado(id, nuevo);
            cargarTabla();
            notificarCambio();
            UITheme.mostrarInfo(this, "Estado actualizado a " + (nuevo ? "ACTIVO" : "INACTIVO"));
        } catch (Exception ex) {
            UITheme.mostrarError(this, "Error al cambiar estado del paciente.", ex);
        }
    }

    private void abrirFormulario(Paciente existente) {
        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this),
                existente == null ? "Registrar Nuevo Paciente" : "Editar Paciente",
                Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(480, 480);
        dlg.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridLayout(11, 2, 8, 8));
        form.setBorder(new EmptyBorder(16, 18, 12, 18));

        JTextField txtCI       = new JTextField(existente != null ? existente.getDocumentoIdentidad() : "");
        JTextField txtNombres  = new JTextField(existente != null ? existente.getNombres() : "");
        JTextField txtApellidos= new JTextField(existente != null ? existente.getApellidos() : "");
        JTextField txtFechaNac = new JTextField(existente != null && existente.getFechaNacimiento() != null
                ? existente.getFechaNacimiento().toString() : "1995-01-15");
        JComboBox<String> cmbGenero = new JComboBox<>(new String[]{"M", "F", "O"});
        if (existente != null && existente.getGenero() != null) cmbGenero.setSelectedItem(existente.getGenero());
        JTextField txtTel      = new JTextField(existente != null ? existente.getTelefono() : "");
        JTextField txtEmail    = new JTextField(existente != null ? existente.getEmail() : "");
        JTextField txtHC       = new JTextField(existente != null ? existente.getNumeroHistoriaClinica() : "");
        if (existente == null) {
            try { txtHC.setText(pacienteDAO.generarSiguienteHistoriaClinica()); } catch (Exception ignored) {}
        }
        JTextField txtDir      = new JTextField(existente != null ? existente.getDireccion() : "Barrio Equipetrol, Santa Cruz");
        JTextField txtEmerg    = new JTextField(existente != null ? existente.getContactoEmergencia() : "");
        JTextField txtSeguro   = new JTextField(existente != null && existente.getSeguroMedico() != null ? existente.getSeguroMedico() : "");

        form.add(new JLabel("CI / Documento (*):")); form.add(txtCI);
        form.add(new JLabel("Nombres (*):")); form.add(txtNombres);
        form.add(new JLabel("Apellidos (*):")); form.add(txtApellidos);
        form.add(new JLabel("Fecha Nac. (YYYY-MM-DD):")); form.add(txtFechaNac);
        form.add(new JLabel("Género:")); form.add(cmbGenero);
        form.add(new JLabel("Teléfono:")); form.add(txtTel);
        form.add(new JLabel("Email:")); form.add(txtEmail);
        form.add(new JLabel("Nro. Historia Clínica (*):")); form.add(txtHC);
        form.add(new JLabel("Dirección:")); form.add(txtDir);
        form.add(new JLabel("Contacto Emergencia:")); form.add(txtEmerg);
        form.add(new JLabel("Seguro Médico (opcional):")); form.add(txtSeguro);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnGuardar = UITheme.crearBoton("Guardar", UITheme.SUCCESS);
        JButton btnCancelar = UITheme.crearBoton("Cancelar", UITheme.TEXT_MUTED);
        btnCancelar.addActionListener(e -> dlg.dispose());

        btnGuardar.addActionListener(e -> {
            try {
                if (txtCI.getText().isBlank() || txtNombres.getText().isBlank() || txtApellidos.getText().isBlank()) {
                    UITheme.mostrarInfo(dlg, "CI, Nombres y Apellidos son obligatorios.");
                    return;
                }
                Paciente p = (existente != null) ? existente : new Paciente();
                p.setDocumentoIdentidad(txtCI.getText().trim());
                p.setNombres(txtNombres.getText().trim());
                p.setApellidos(txtApellidos.getText().trim());
                p.setFechaNacimiento(txtFechaNac.getText().isBlank() ? null : LocalDate.parse(txtFechaNac.getText().trim()));
                p.setGenero((String) cmbGenero.getSelectedItem());
                p.setTelefono(txtTel.getText().trim());
                p.setEmail(txtEmail.getText().trim());
                p.setNumeroHistoriaClinica(txtHC.getText().trim());
                p.setDireccion(txtDir.getText().trim());
                p.setContactoEmergencia(txtEmerg.getText().trim());
                p.setSeguroMedico(txtSeguro.getText().isBlank() ? null : txtSeguro.getText().trim());
                if (existente == null) {
                    p.setActivo(true);
                    pacienteDAO.insertar(p);
                } else {
                    pacienteDAO.actualizar(p);
                }
                dlg.dispose();
                cargarTabla();
                notificarCambio();
                UITheme.mostrarInfo(this, "Paciente guardado exitosamente.");
            } catch (Exception ex) {
                UITheme.mostrarError(dlg, "No se pudo guardar el paciente.", ex);
            }
        });

        botones.add(btnCancelar);
        botones.add(btnGuardar);

        dlg.setLayout(new BorderLayout());
        dlg.add(form, BorderLayout.CENTER);
        dlg.add(botones, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void abrirHistoriaClinica() {
        Integer id = getIdSeleccionado();
        if (id == null) return;
        try {
            Paciente p = pacienteDAO.buscarPorId(id);
            consultaDAO.obtenerOCrearHistoriaId(id);
            HistoriaClinica hc = consultaDAO.obtenerHistoriaPorPaciente(id);
            if (hc == null) return;

            JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this),
                    "Historia Clínica — " + p.getNombreCompleto() + " (" + p.getNumeroHistoriaClinica() + ")",
                    Dialog.ModalityType.APPLICATION_MODAL);
            dlg.setSize(520, 440);
            dlg.setLocationRelativeTo(this);

            JPanel panel = new JPanel(new GridLayout(4, 1, 8, 8));
            panel.setBorder(new EmptyBorder(12, 16, 12, 16));

            JTextArea txtAntPers = new JTextArea(hc.getAntecedentesPersonales() != null ? hc.getAntecedentesPersonales() : "", 3, 40);
            JTextArea txtAntFam  = new JTextArea(hc.getAntecedentesFamiliares() != null ? hc.getAntecedentesFamiliares() : "", 3, 40);
            JTextArea txtAlerg   = new JTextArea(hc.getAlergias() != null ? hc.getAlergias() : "", 2, 40);
            JTextArea txtObs     = new JTextArea(hc.getObservacionesGenerales() != null ? hc.getObservacionesGenerales() : "", 3, 40);

            panel.add(envolverArea("Antecedentes Personales:", txtAntPers));
            panel.add(envolverArea("Antecedentes Familiares:", txtAntFam));
            panel.add(envolverArea("Alergias:", txtAlerg));
            panel.add(envolverArea("Observaciones Generales:", txtObs));

            JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton btnGuardar = UITheme.crearBoton("Guardar Historia", UITheme.SUCCESS);
            JButton btnCerrar = UITheme.crearBoton("Cerrar", UITheme.TEXT_MUTED);
            btnCerrar.addActionListener(e -> dlg.dispose());
            btnGuardar.addActionListener(e -> {
                try {
                    hc.setAntecedentesPersonales(txtAntPers.getText().trim());
                    hc.setAntecedentesFamiliares(txtAntFam.getText().trim());
                    hc.setAlergias(txtAlerg.getText().trim());
                    hc.setObservacionesGenerales(txtObs.getText().trim());
                    consultaDAO.actualizarHistoria(hc);
                    dlg.dispose();
                    UITheme.mostrarInfo(this, "Historia clínica actualizada.");
                } catch (Exception ex) {
                    UITheme.mostrarError(dlg, "Error al actualizar historia clínica.", ex);
                }
            });
            btns.add(btnCerrar);
            btns.add(btnGuardar);

            dlg.setLayout(new BorderLayout());
            dlg.add(panel, BorderLayout.CENTER);
            dlg.add(btns, BorderLayout.SOUTH);
            dlg.setVisible(true);
        } catch (Exception ex) {
            UITheme.mostrarError(this, "Error al abrir historia clínica.", ex);
        }
    }

    private JPanel envolverArea(String titulo, JTextArea area) {
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.add(new JLabel(titulo), BorderLayout.NORTH);
        p.add(new JScrollPane(area), BorderLayout.CENTER);
        return p;
    }

    private void notificarCambio() {
        if (onDataChanged != null) onDataChanged.run();
    }
}
