package com.mednur.ui;

import com.mednur.model.Usuario;
import com.mednur.service.AutenticacionService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * LoginFrame — Pantalla de autenticación segura (SHA-256 + salt) para MEDNUR Equipetrol.
 */
public class LoginFrame extends JFrame {

    private final JTextField txtUsuario = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);
    private final JLabel lblMensaje = new JLabel(" ");
    private final AutenticacionService authService = new AutenticacionService();

    public LoginFrame() {
        setTitle("Clínica MEDNUR — Inicio de Sesión");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 410);
        setLocationRelativeTo(null);
        setResizable(false);
        construirUI();
    }

    private void construirUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_LIGHT);

        // Banner superior Azul Marino (#0F2942) con acento Amarillo Oro (#E5B80B)
        JPanel banner = new JPanel(new GridLayout(3, 1, 2, 2));
        banner.setBackground(UITheme.PRIMARY);
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, UITheme.GOLD),
                new EmptyBorder(20, 24, 18, 24)));

        JLabel lblLogo = new JLabel("CLÍNICA MEDNUR", SwingConstants.CENTER);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblLogo.setForeground(Color.WHITE);

        JLabel lblSuc = new JLabel("Sucursal Equipetrol — Santa Cruz de la Sierra, Bolivia", SwingConstants.CENTER);
        lblSuc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSuc.setForeground(UITheme.MINT_LIGHT);

        JLabel lblSub = new JLabel("Sistema de Gestión de Citas Médicas y Contabilidad", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblSub.setForeground(UITheme.GOLD_BRIGHT);

        banner.add(lblLogo);
        banner.add(lblSuc);
        banner.add(lblSub);
        root.add(banner, BorderLayout.NORTH);

        // Formulario central
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(24, 34, 18, 34));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel lblIng = new JLabel("Acceso al Sistema");
        lblIng.setFont(UITheme.FONT_SUBTITLE);
        lblIng.setForeground(UITheme.PRIMARY);
        form.add(lblIng, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; gbc.gridx = 0;
        JLabel l1 = new JLabel("Usuario:");
        l1.setFont(UITheme.FONT_BOLD);
        form.add(l1, gbc);

        gbc.gridx = 1;
        txtUsuario.setFont(UITheme.FONT_REGULAR);
        txtUsuario.setText("admin");
        form.add(txtUsuario, gbc);

        gbc.gridy = 2; gbc.gridx = 0;
        JLabel l2 = new JLabel("Contraseña:");
        l2.setFont(UITheme.FONT_BOLD);
        form.add(l2, gbc);

        gbc.gridx = 1;
        txtPassword.setFont(UITheme.FONT_REGULAR);
        form.add(txtPassword, gbc);

        gbc.gridy = 3; gbc.gridx = 0; gbc.gridwidth = 2;
        lblMensaje.setFont(UITheme.FONT_SMALL);
        lblMensaje.setForeground(UITheme.DANGER);
        lblMensaje.setHorizontalAlignment(SwingConstants.CENTER);
        form.add(lblMensaje, gbc);

        gbc.gridy = 4;
        JButton btnLogin = UITheme.crearBoton("Ingresar al Sistema", UITheme.ACCENT);
        btnLogin.setPreferredSize(new Dimension(200, 36));
        btnLogin.addActionListener(e -> intentarLogin());
        form.add(btnLogin, gbc);

        getRootPane().setDefaultButton(btnLogin);
        root.add(form, BorderLayout.CENTER);

        // Pie informativo con usuarios de prueba
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(UITheme.BG_LIGHT);
        footer.setBorder(new EmptyBorder(8, 16, 12, 16));
        JLabel lblHint = new JLabel(
                "<html><center>Usuarios de prueba: <b>admin</b> (Admin123!) | "
                + "<b>recepcion1</b> (Recep456@) | <b>dr.mendez</b> (Medico789#)</center></html>",
                SwingConstants.CENTER);
        lblHint.setFont(UITheme.FONT_SMALL);
        lblHint.setForeground(UITheme.TEXT_MUTED);
        footer.add(lblHint, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void intentarLogin() {
        String user = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword());
        lblMensaje.setText("Verificando credenciales...");
        lblMensaje.setForeground(UITheme.TEXT_MUTED);

        try {
            Usuario u = authService.autenticar(user, pass);
            if (u != null) {
                dispose();
                SwingUtilities.invokeLater(() -> {
                    MainFrame main = new MainFrame(u);
                    main.setVisible(true);
                });
            } else {
                lblMensaje.setText("Usuario o contraseña incorrectos, o cuenta inactiva.");
                lblMensaje.setForeground(UITheme.DANGER);
                txtPassword.setText("");
                txtPassword.requestFocus();
            }
        } catch (Exception ex) {
            lblMensaje.setText("Error de conexión con MySQL.");
            lblMensaje.setForeground(UITheme.DANGER);
            UITheme.mostrarError(this, "No se pudo conectar con la base de datos MySQL.", ex);
        }
    }
}
