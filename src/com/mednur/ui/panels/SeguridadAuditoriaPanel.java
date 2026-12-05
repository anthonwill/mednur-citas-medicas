package com.mednur.ui.panels;

import com.mednur.dao.AuditoriaDAO;
import com.mednur.model.LogAuditoria;
import com.mednur.model.Usuario;
import com.mednur.model.enums.RolUsuario;
import com.mednur.service.AutenticacionService;
import com.mednur.ui.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * SeguridadAuditoriaPanel — Gestión de Usuarios/Roles y Monitoreo del LogAuditoria.
 * Visible únicamente para el rol ADMINISTRADOR.
 */
public class SeguridadAuditoriaPanel extends JPanel {

    private final AutenticacionService authService = new AutenticacionService();
    private final AuditoriaDAO auditoriaDAO = new AuditoriaDAO();

    private final DefaultTableModel modeloUsuarios = new DefaultTableModel(
            new String[]{"ID", "Username", "Rol", "ID Persona", "Activo", "Último Acceso"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tablaUsuarios = new JTable(modeloUsuarios);

    private final DefaultTableModel modeloLogs = new DefaultTableModel(
            new String[]{"ID Log", "Fecha/Hora", "Usuario", "Tabla", "Operación", "ID Reg.", "Datos Anteriores", "Datos Nuevos"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tablaLogs = new JTable(modeloLogs);

    private final JComboBox<String> cmbTabla = new JComboBox<>(
            new String[]{"TODAS", "cita", "pago", "paciente", "medico", "usuario"});
    private final JComboBox<String> cmbOp = new JComboBox<>(
            new String[]{"TODAS", "INSERT", "UPDATE", "DELETE", "LOGIN", "LOGOUT"});

    public SeguridadAuditoriaPanel() {
        setLayout(new BorderLayout(8, 8));
        setBackground(UITheme.BG_LIGHT);
        setBorder(new EmptyBorder(8, 12, 12, 12));

        add(UITheme.crearEncabezadoPanel("Seguridad, Usuarios y Auditoría del Sistema",
                "Capa de Seguridad UML: RolUsuario, Usuario (SHA-256 + salt) y LogAuditoria (Triggers + App)"),
                BorderLayout.NORTH);

        // Panel superior: Usuarios
        JPanel pUsers = new JPanel(new BorderLayout(4, 4));
        pUsers.setBackground(UITheme.BG_LIGHT);
        JPanel tbUsers = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        tbUsers.setBackground(Color.WHITE);
        JButton btnNuevoUsr = UITheme.crearBoton("+ Nuevo Usuario", UITheme.SUCCESS);
        btnNuevoUsr.addActionListener(e -> crearUsuario());
        JButton btnToggle = UITheme.crearBoton("Activar / Desactivar", UITheme.WARNING);
        btnToggle.addActionListener(e -> toggleUsuario());
        JButton btnReset = UITheme.crearBoton("Cambiar Contraseña", UITheme.ACCENT);
        btnReset.addActionListener(e -> cambiarPasswordUsuario());
        JButton btnRefUsr = UITheme.crearBoton("Refrescar", UITheme.PRIMARY);
        btnRefUsr.addActionListener(e -> cargarTodo());
        tbUsers.add(new JLabel("Gestión de Usuarios:"));
        tbUsers.add(btnNuevoUsr);
        tbUsers.add(btnToggle);
        tbUsers.add(btnReset);
        tbUsers.add(btnRefUsr);

        UITheme.estilizarTabla(tablaUsuarios);
        tablaUsuarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        pUsers.add(tbUsers, BorderLayout.NORTH);
        pUsers.add(new JScrollPane(tablaUsuarios), BorderLayout.CENTER);

        // Panel inferior: Log de Auditoría
        JPanel pLogs = new JPanel(new BorderLayout(4, 4));
        pLogs.setBackground(UITheme.BG_LIGHT);
        JPanel tbLogs = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        tbLogs.setBackground(Color.WHITE);
        tbLogs.add(new JLabel("Log de Auditoría — Tabla:"));
        tbLogs.add(cmbTabla);
        tbLogs.add(new JLabel("Operación:"));
        tbLogs.add(cmbOp);
        JButton btnFiltLogs = UITheme.crearBoton("Filtrar Logs", UITheme.PRIMARY);
        btnFiltLogs.addActionListener(e -> cargarLogs());
        tbLogs.add(btnFiltLogs);

        UITheme.estilizarTabla(tablaLogs);
        pLogs.add(tbLogs, BorderLayout.NORTH);
        pLogs.add(new JScrollPane(tablaLogs), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, pUsers, pLogs);
        split.setResizeWeight(0.36);
        add(split, BorderLayout.CENTER);

        cargarTodo();
    }

    public void cargarTodo() {
        cargarUsuarios();
        cargarLogs();
    }

    private void cargarUsuarios() {
        try {
            modeloUsuarios.setRowCount(0);
            List<Usuario> lista = authService.listarUsuarios();
            for (Usuario u : lista) {
                modeloUsuarios.addRow(new Object[]{
                        u.getIdUsuario(),
                        u.getUsername(),
                        u.getRol().name(),
                        u.getIdPersona() != null ? u.getIdPersona() : "-",
                        u.isActivo() ? "ACTIVO" : "INACTIVO",
                        u.getUltimoAcceso() != null ? u.getUltimoAcceso().toString().replace('T', ' ') : "Sin acceso"
                });
            }
        } catch (Exception ex) {
            UITheme.mostrarError(this, "Error al cargar usuarios.", ex);
        }
    }

    private void cargarLogs() {
        try {
            modeloLogs.setRowCount(0);
            List<LogAuditoria> logs = auditoriaDAO.listarPorFiltros(
                    (String) cmbTabla.getSelectedItem(), (String) cmbOp.getSelectedItem());
            for (LogAuditoria l : logs) {
                modeloLogs.addRow(new Object[]{
                        l.getIdLog(),
                        l.getFechaHora() != null ? l.getFechaHora().toString().replace('T', ' ') : "",
                        l.getUsuarioResponsable(),
                        l.getTablaAfectada(),
                        l.getOperacion(),
                        l.getRegistroId() != null ? l.getRegistroId() : "-",
                        l.getDatosAnteriores() != null ? l.getDatosAnteriores() : "",
                        l.getDatosNuevos() != null ? l.getDatosNuevos() : ""
                });
            }
        } catch (Exception ex) {
            UITheme.mostrarError(this, "Error al cargar log de auditoría.", ex);
        }
    }

    private void crearUsuario() {
        JTextField txtUser = new JTextField();
        JPasswordField txtPass = new JPasswordField();
        JComboBox<RolUsuario> cmbRol = new JComboBox<>(RolUsuario.values());
        JTextField txtIdPers = new JTextField();

        JPanel p = new JPanel(new GridLayout(4, 2, 6, 6));
        p.add(new JLabel("Username (*):")); p.add(txtUser);
        p.add(new JLabel("Contraseña (min 6):")); p.add(txtPass);
        p.add(new JLabel("Rol:")); p.add(cmbRol);
        p.add(new JLabel("ID Persona (opcional):")); p.add(txtIdPers);

        if (JOptionPane.showConfirmDialog(this, p, "Crear Nuevo Usuario", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                Integer idP = txtIdPers.getText().isBlank() ? null : Integer.parseInt(txtIdPers.getText().trim());
                authService.crearUsuario(txtUser.getText(), new String(txtPass.getPassword()),
                        (RolUsuario) cmbRol.getSelectedItem(), idP);
                cargarTodo();
                UITheme.mostrarInfo(this, "Usuario creado con contraseña cifrada (SHA-256 + salt).");
            } catch (Exception ex) {
                UITheme.mostrarError(this, "No se pudo crear el usuario.", ex);
            }
        }
    }

    private void toggleUsuario() {
        int row = tablaUsuarios.getSelectedRow();
        if (row < 0) { UITheme.mostrarInfo(this, "Seleccione un usuario."); return; }
        int mRow = tablaUsuarios.convertRowIndexToModel(row);
        int id = (Integer) modeloUsuarios.getValueAt(mRow, 0);
        boolean activoActual = "ACTIVO".equals(modeloUsuarios.getValueAt(mRow, 4));
        try {
            authService.cambiarEstadoUsuario(id, !activoActual);
            cargarTodo();
        } catch (Exception ex) {
            UITheme.mostrarError(this, "Error al cambiar estado del usuario.", ex);
        }
    }

    private void cambiarPasswordUsuario() {
        int row = tablaUsuarios.getSelectedRow();
        if (row < 0) { UITheme.mostrarInfo(this, "Seleccione un usuario."); return; }
        int mRow = tablaUsuarios.convertRowIndexToModel(row);
        int id = (Integer) modeloUsuarios.getValueAt(mRow, 0);
        String username = (String) modeloUsuarios.getValueAt(mRow, 1);

        JPasswordField txtNueva = new JPasswordField();
        int res = JOptionPane.showConfirmDialog(this, txtNueva,
                "Nueva contraseña para '" + username + "'", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                authService.cambiarPassword(id, new String(txtNueva.getPassword()));
                cargarLogs();
                UITheme.mostrarInfo(this, "Contraseña actualizada exitosamente.");
            } catch (Exception ex) {
                UITheme.mostrarError(this, "Error al cambiar contraseña.", ex);
            }
        }
    }
}
