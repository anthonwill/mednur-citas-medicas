package com.mednur.ui;

import com.mednur.model.Usuario;
import com.mednur.model.enums.RolUsuario;
import com.mednur.service.AutenticacionService;
import com.mednur.ui.panels.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * MainFrame — Ventana principal del Sistema de Gestión de Citas Médicas MEDNUR.
 * Aplica control de acceso basado en RolUsuario (ADMINISTRADOR, RECEPCION, MEDICO)
 * y actualiza automáticamente el Dashboard JFreeChart al cambiar datos en cualquier módulo.
 */
public class MainFrame extends JFrame {

    private final Usuario usuario;
    private final AutenticacionService authService = new AutenticacionService();

    private DashboardPanel dashboardPanel;
    private CitasPanel citasPanel;
    private PacientesPanel pacientesPanel;
    private MedicosPanel medicosPanel;
    private ContabilidadPanel contabilidadPanel;
    private ConsultasReportesPanel consultasReportesPanel;
    private DiagramasPanel diagramasPanel;
    private SeguridadAuditoriaPanel seguridadPanel;

    public MainFrame(Usuario usuario) {
        this.usuario = usuario;
        setTitle("Clínica MEDNUR — Sucursal Equipetrol (Santa Cruz, Bolivia) | Usuario: "
                + usuario.getUsername() + " [" + usuario.getRol() + "]");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 820);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        construirUI();
    }

    private void construirUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_LIGHT);

        // Barra superior institucional Azul Marino (#0F2942) + borde Amarillo Oro (#E5B80B)
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UITheme.PRIMARY);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, UITheme.GOLD),
                new EmptyBorder(10, 16, 10, 16)));

        JPanel brandBox = new JPanel(new GridLayout(2, 1));
        brandBox.setOpaque(false);
        JLabel lblBrand = new JLabel("CLÍNICA MEDNUR — SUCURSAL EQUIPETROL");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblBrand.setForeground(Color.WHITE);
        JLabel lblLoc = new JLabel("Santa Cruz de la Sierra, Bolivia  •  Sistema de Gestión de Citas Médicas, Contabilidad y Auditoría");
        lblLoc.setFont(UITheme.FONT_SMALL);
        lblLoc.setForeground(UITheme.MINT_LIGHT);
        brandBox.add(lblBrand);
        brandBox.add(lblLoc);

        JPanel userBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
        userBox.setOpaque(false);
        JLabel lblUsr = new JLabel("Sesión: " + usuario.getUsername() + " (" + usuario.getRol() + ")");
        lblUsr.setFont(UITheme.FONT_BOLD);
        lblUsr.setForeground(UITheme.GOLD_BRIGHT);

        JButton btnCambiarPass = UITheme.crearBoton("Cambiar Clave", UITheme.MINT);
        btnCambiarPass.addActionListener(e -> cambiarMiPassword());

        JButton btnSalir = UITheme.crearBoton("Cerrar Sesión", UITheme.DANGER);
        btnSalir.addActionListener(e -> cerrarSesion());

        userBox.add(lblUsr);
        userBox.add(btnCambiarPass);
        userBox.add(btnSalir);

        topBar.add(brandBox, BorderLayout.WEST);
        topBar.add(userBox, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        // Callback central: al modificar cualquier dato, refresca Dashboard y módulos relacionados
        Runnable onDataChanged = () -> {
            if (dashboardPanel != null) dashboardPanel.recargarDatos();
            if (contabilidadPanel != null) contabilidadPanel.cargarDatos();
            if (seguridadPanel != null) seguridadPanel.cargarTodo();
        };

        // Pestañas según rol del usuario
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BOLD);
        tabs.setBackground(Color.WHITE);

        RolUsuario rol = usuario.getRol();
        boolean esAdmin = (rol == RolUsuario.ADMINISTRADOR);
        boolean esRecep = (rol == RolUsuario.RECEPCION);
        boolean esMed   = (rol == RolUsuario.MEDICO);

        dashboardPanel = new DashboardPanel();
        tabs.addTab("Dashboard (5 Gráficos)", dashboardPanel);

        citasPanel = new CitasPanel(onDataChanged);
        tabs.addTab("Citas y Consultas", citasPanel);

        pacientesPanel = new PacientesPanel(onDataChanged, esMed);
        tabs.addTab("Pacientes e Historia", pacientesPanel);

        if (esAdmin || esRecep) {
            medicosPanel = new MedicosPanel(onDataChanged, esRecep);
            tabs.addTab("Médicos y Horarios", medicosPanel);

            contabilidadPanel = new ContabilidadPanel(onDataChanged);
            tabs.addTab("Contabilidad y Cobros", contabilidadPanel);
        }

        consultasReportesPanel = new ConsultasReportesPanel();
        tabs.addTab("10 Consultas y 7 Reportes", consultasReportesPanel);

        diagramasPanel = new DiagramasPanel();
        tabs.addTab("Diagramas (UML y BD)", diagramasPanel);

        if (esAdmin) {
            seguridadPanel = new SeguridadAuditoriaPanel();
            tabs.addTab("Seguridad y Auditoría", seguridadPanel);
        }

        // Al volver al Dashboard, asegurar datos 100% frescos desde MySQL
        tabs.addChangeListener(e -> {
            Component sel = tabs.getSelectedComponent();
            if (sel == dashboardPanel) {
                dashboardPanel.recargarDatos();
            } else if (sel == citasPanel) {
                citasPanel.cargarTabla();
            } else if (sel == contabilidadPanel && contabilidadPanel != null) {
                contabilidadPanel.cargarDatos();
            } else if (sel == seguridadPanel && seguridadPanel != null) {
                seguridadPanel.cargarTodo();
            }
        });

        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void cambiarMiPassword() {
        JPasswordField txtNueva = new JPasswordField();
        int res = JOptionPane.showConfirmDialog(this, txtNueva,
                "Ingrese su nueva contraseña (mínimo 6 caracteres):", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                authService.cambiarPassword(usuario.getIdUsuario(), new String(txtNueva.getPassword()));
                UITheme.mostrarInfo(this, "Contraseña actualizada correctamente.");
            } catch (Exception ex) {
                UITheme.mostrarError(this, "No se pudo cambiar la contraseña.", ex);
            }
        }
    }

    private void cerrarSesion() {
        authService.cerrarSesion();
        dispose();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
