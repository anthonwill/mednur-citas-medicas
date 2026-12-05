package com.mednur.ui.panels;

import com.mednur.ui.UITheme;
import com.mednur.util.ConexionBD;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.*;
import java.util.List;

/**
 * DiagramasPanel — Visor interactivo integrado en la aplicación para:
 *   1. Diagrama de Clases UML (vectorizado con Zoom + apertura de Diagrama_MEDNUR.pdf)
 *   2. Diagrama de Estructura de Base de Datos (ER / BCNF cargado en vivo desde MySQL information_schema)
 */
public class DiagramasPanel extends JPanel {

    private double zoomUml = 1.0;
    private double zoomBd  = 1.0;

    private UmlCanvas umlCanvas;
    private ErCanvas  erCanvas;
    private final DefaultTableModel modeloRelaciones = new DefaultTableModel(
            new String[]{"Tabla Origen", "Columna FK", "→ Tabla Referenciada", "Columna PK", "Restricción"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public DiagramasPanel() {
        setLayout(new BorderLayout(8, 8));
        setBackground(UITheme.BG_LIGHT);
        setBorder(new EmptyBorder(8, 12, 12, 12));

        add(UITheme.crearEncabezadoPanel("Diagramas de Arquitectura — Clases UML y Estructura de Base de Datos",
                "Visualización interactiva con zoom del Diagrama de Clases MEDNUR y del esquema BCNF en vivo desde MySQL"),
                BorderLayout.NORTH);

        JTabbedPane subTabs = new JTabbedPane();
        subTabs.setFont(UITheme.FONT_BOLD);
        subTabs.addTab("Diagrama de Clases (UML)", crearTabDiagramaClases());
        subTabs.addTab("Estructura de Base de Datos (ER / BCNF)", crearTabDiagramaBD());
        add(subTabs, BorderLayout.CENTER);
    }

    private JPanel crearTabDiagramaClases() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBackground(UITheme.BG_LIGHT);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        toolbar.setBackground(Color.WHITE);

        JLabel lblZoom = new JLabel("Zoom: 100%");
        lblZoom.setFont(UITheme.FONT_BOLD);

        umlCanvas = new UmlCanvas();

        JButton btnMas = UITheme.crearBoton("Zoom +", UITheme.PRIMARY);
        btnMas.addActionListener(e -> {
            zoomUml = Math.min(2.0, zoomUml + 0.15);
            umlCanvas.setZoom(zoomUml);
            lblZoom.setText("Zoom: " + Math.round(zoomUml * 100) + "%");
        });

        JButton btnMenos = UITheme.crearBoton("Zoom -", UITheme.PRIMARY);
        btnMenos.addActionListener(e -> {
            zoomUml = Math.max(0.55, zoomUml - 0.15);
            umlCanvas.setZoom(zoomUml);
            lblZoom.setText("Zoom: " + Math.round(zoomUml * 100) + "%");
        });

        JButton btnReset = UITheme.crearBoton("100%", UITheme.TEXT_MUTED);
        btnReset.addActionListener(e -> {
            zoomUml = 1.0;
            umlCanvas.setZoom(zoomUml);
            lblZoom.setText("Zoom: 100%");
        });

        JButton btnPdf = UITheme.crearBoton("Abrir Diagrama_Clases_MEDNUR.pdf", UITheme.GOLD_BRIGHT);
        btnPdf.addActionListener(e -> abrirArchivoExterno("recursos/diagramas/Diagrama_Clases_MEDNUR.pdf"));

        toolbar.add(new JLabel("Diagrama de Clases UML MEDNUR:"));
        toolbar.add(btnMenos);
        toolbar.add(btnReset);
        toolbar.add(btnMas);
        toolbar.add(lblZoom);
        toolbar.add(btnPdf);

        JScrollPane scroll = new JScrollPane(umlCanvas);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        scroll.getHorizontalScrollBar().setUnitIncrement(20);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearTabDiagramaBD() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBackground(UITheme.BG_LIGHT);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        toolbar.setBackground(Color.WHITE);

        JLabel lblZoom = new JLabel("Zoom: 100%");
        lblZoom.setFont(UITheme.FONT_BOLD);

        erCanvas = new ErCanvas();

        JButton btnMas = UITheme.crearBoton("Zoom +", UITheme.PRIMARY);
        btnMas.addActionListener(e -> {
            zoomBd = Math.min(2.0, zoomBd + 0.15);
            erCanvas.setZoom(zoomBd);
            lblZoom.setText("Zoom: " + Math.round(zoomBd * 100) + "%");
        });

        JButton btnMenos = UITheme.crearBoton("Zoom -", UITheme.PRIMARY);
        btnMenos.addActionListener(e -> {
            zoomBd = Math.max(0.55, zoomBd - 0.15);
            erCanvas.setZoom(zoomBd);
            lblZoom.setText("Zoom: " + Math.round(zoomBd * 100) + "%");
        });

        JButton btnReset = UITheme.crearBoton("100%", UITheme.TEXT_MUTED);
        btnReset.addActionListener(e -> {
            zoomBd = 1.0;
            erCanvas.setZoom(zoomBd);
            lblZoom.setText("Zoom: 100%");
        });

        JButton btnRecargar = UITheme.crearBoton("Recargar desde MySQL", UITheme.MINT);
        btnRecargar.addActionListener(e -> cargarEsquemaDesdeMySQL());

        JButton btnPdfBd = UITheme.crearBoton("Abrir Diagrama_Base_Datos_MEDNUR.pdf", UITheme.GOLD_BRIGHT);
        btnPdfBd.addActionListener(e -> abrirArchivoExterno("recursos/diagramas/Diagrama_Base_Datos_MEDNUR.pdf"));

        toolbar.add(new JLabel("Estructura BCNF (db_mednur_equipetrol):"));
        toolbar.add(btnMenos);
        toolbar.add(btnReset);
        toolbar.add(btnMas);
        toolbar.add(lblZoom);
        toolbar.add(btnRecargar);
        toolbar.add(btnPdfBd);

        JScrollPane scrollDiagrama = new JScrollPane(erCanvas);
        scrollDiagrama.getVerticalScrollBar().setUnitIncrement(20);
        scrollDiagrama.getHorizontalScrollBar().setUnitIncrement(20);

        JTable tablaRel = new JTable(modeloRelaciones);
        UITheme.estilizarTabla(tablaRel);
        JPanel panelRel = new JPanel(new BorderLayout(4, 4));
        panelRel.setBackground(UITheme.BG_LIGHT);
        JLabel lblRel = new JLabel("Relaciones de Clave Foránea (FK) verificadas en tiempo real desde information_schema:");
        lblRel.setFont(UITheme.FONT_SUBTITLE);
        lblRel.setForeground(UITheme.PRIMARY);
        lblRel.setBorder(new EmptyBorder(4, 4, 4, 4));
        panelRel.add(lblRel, BorderLayout.NORTH);
        panelRel.add(new JScrollPane(tablaRel), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollDiagrama, panelRel);
        split.setResizeWeight(0.72);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(split, BorderLayout.CENTER);

        cargarEsquemaDesdeMySQL();
        return panel;
    }

    private void abrirArchivoExterno(String nombreArchivo) {
        try {
            File f = new File(nombreArchivo);
            if (!f.exists()) {
                UITheme.mostrarInfo(this, "No se encontró el archivo: " + f.getAbsolutePath());
                return;
            }
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(f);
            } else {
                UITheme.mostrarInfo(this, "Archivo disponible en: " + f.getAbsolutePath());
            }
        } catch (Exception ex) {
            UITheme.mostrarError(this, "No se pudo abrir " + nombreArchivo, ex);
        }
    }

    private void cargarEsquemaDesdeMySQL() {
        try {
            Connection conn = ConexionBD.getInstancia().getConexion();
            Map<String, List<ColInfo>> tablas = new LinkedHashMap<>();

            String sqlCols = "SELECT c.TABLE_NAME, c.COLUMN_NAME, c.COLUMN_TYPE, c.COLUMN_KEY "
                    + "FROM information_schema.COLUMNS c "
                    + "JOIN information_schema.TABLES t ON c.TABLE_SCHEMA = t.TABLE_SCHEMA AND c.TABLE_NAME = t.TABLE_NAME "
                    + "WHERE c.TABLE_SCHEMA = 'db_mednur_equipetrol' AND t.TABLE_TYPE = 'BASE TABLE' "
                    + "ORDER BY c.TABLE_NAME, c.ORDINAL_POSITION";
            try (PreparedStatement ps = conn.prepareStatement(sqlCols);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String tbl = rs.getString("TABLE_NAME");
                    tablas.computeIfAbsent(tbl, k -> new ArrayList<>()).add(new ColInfo(
                            rs.getString("COLUMN_NAME"),
                            rs.getString("COLUMN_TYPE"),
                            rs.getString("COLUMN_KEY")
                    ));
                }
            }

            List<FkRel> fks = new ArrayList<>();
            modeloRelaciones.setRowCount(0);
            String sqlFks = "SELECT TABLE_NAME, COLUMN_NAME, REFERENCED_TABLE_NAME, REFERENCED_COLUMN_NAME, CONSTRAINT_NAME "
                    + "FROM information_schema.KEY_COLUMN_USAGE "
                    + "WHERE TABLE_SCHEMA = 'db_mednur_equipetrol' AND REFERENCED_TABLE_NAME IS NOT NULL "
                    + "ORDER BY TABLE_NAME, COLUMN_NAME";
            try (PreparedStatement ps = conn.prepareStatement(sqlFks);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    FkRel fk = new FkRel(
                            rs.getString("TABLE_NAME"),
                            rs.getString("COLUMN_NAME"),
                            rs.getString("REFERENCED_TABLE_NAME"),
                            rs.getString("REFERENCED_COLUMN_NAME"),
                            rs.getString("CONSTRAINT_NAME")
                    );
                    fks.add(fk);
                    modeloRelaciones.addRow(new Object[]{fk.fromTable, fk.fromCol, fk.toTable, fk.toCol, fk.constraint});
                }
            }

            erCanvas.setSchema(tablas, fks);
        } catch (Exception ex) {
            UITheme.mostrarError(this, "Error al leer estructura de MySQL.", ex);
        }
    }

    // ═══════════════════════════════════════════════════════════════
    // CANVAS 1: DIAGRAMA DE CLASES UML MEDNUR
    // ═══════════════════════════════════════════════════════════════
    private static class UmlBox {
        String nombre, estereotipo;
        List<String> atributos, metodos;
        int x, y, w, h;
        Color headerColor;

        UmlBox(String nombre, String estereotipo, Color headerColor, int x, int y, int w,
               String[] attrs, String[] meths) {
            this.nombre = nombre;
            this.estereotipo = estereotipo;
            this.headerColor = headerColor;
            this.x = x; this.y = y; this.w = w;
            this.atributos = Arrays.asList(attrs);
            this.metodos   = Arrays.asList(meths);
            int headerH = (estereotipo != null && !estereotipo.isEmpty()) ? 42 : 28;
            int attrH   = Math.max(18, atributos.size() * 15 + 10);
            int methH   = metodos.isEmpty() ? 0 : (metodos.size() * 15 + 10);
            this.h = headerH + attrH + methH;
        }
    }

    private static class UmlCanvas extends JPanel {
        private double zoom = 1.0;
        private static final int BASE_W = 1660;
        private static final int BASE_H = 1120;
        private final Map<String, UmlBox> boxes = new LinkedHashMap<>();

        UmlCanvas() {
            setBackground(Color.WHITE);
            construirCajas();
            setZoom(1.0);
        }

        void setZoom(double z) {
            this.zoom = z;
            setPreferredSize(new Dimension((int) (BASE_W * zoom), (int) (BASE_H * zoom)));
            revalidate();
            repaint();
        }

        private void construirCajas() {
            Color cSec  = new Color(108, 52, 131);
            Color cDom  = new Color(15, 61, 94);
            Color cCont = new Color(30, 132, 73);
            Color cSrv  = new Color(20, 145, 155);

            // Capa Seguridad y Auditoría (Izquierda)
            boxes.put("RolUsuario", new UmlBox("RolUsuario", "<<enum>>", cSec, 40, 80, 210,
                    new String[]{"ADMINISTRADOR", "RECEPCION", "MEDICO"}, new String[]{}));
            boxes.put("Usuario", new UmlBox("Usuario", null, cSec, 40, 200, 250,
                    new String[]{"- id_usuario: int", "- username: String", "- password_hash: String", "- rol: RolUsuario", "- activo: boolean"},
                    new String[]{"+ autenticar(password): boolean", "+ cambiarPassword(nueva): void"}));
            boxes.put("LogAuditoria", new UmlBox("LogAuditoria", null, cSec, 40, 410, 250,
                    new String[]{"- id_log: int", "- tabla_afectada: String", "- operacion: String", "- usuario_responsable: String", "- fecha_hora: DateTime", "- datos_anteriores / nuevos"},
                    new String[]{"+ registrarLog(): void"}));

            // Capa de Dominio (Centro)
            boxes.put("Persona", new UmlBox("Persona", "<<abstract>>", cDom, 510, 60, 260,
                    new String[]{"# id_persona: int", "# documento_identidad: String", "# nombres / apellidos: String", "# telefono / email: String", "# fecha_nacimiento: Date", "# genero: String"},
                    new String[]{"+ getNombreCompleto(): String", "+ calcularEdad(): int"}));

            boxes.put("Medico", new UmlBox("Medico", null, cDom, 350, 285, 250,
                    new String[]{"- matricula_profesional: String", "- consultorio: String"},
                    new String[]{"+ consultarDisponibilidad(f,h): bool"}));

            boxes.put("Paciente", new UmlBox("Paciente", null, cDom, 660, 285, 250,
                    new String[]{"- numero_historia_clinica: String", "- direccion: String", "- contacto_emergencia: String"},
                    new String[]{"+ getHistorialCitas(): List<Cita>"}));

            boxes.put("Especialidad", new UmlBox("Especialidad", null, cDom, 350, 440, 230,
                    new String[]{"- id_especialidad: int", "- nombre: String", "- descripcion: String", "- estado: boolean"},
                    new String[]{"+ listarMedicos(): List<Medico>"}));

            boxes.put("HorarioAtencion", new UmlBox("HorarioAtencion", null, cDom, 350, 620, 230,
                    new String[]{"- id_horario: int", "- dia_semana: String", "- hora_inicio / hora_fin: Time", "- duracion_cita_min: int"},
                    new String[]{"+ esHorarioValido(hora): boolean"}));

            boxes.put("EstadoCita", new UmlBox("EstadoCita", "<<enum>>", cDom, 620, 660, 170,
                    new String[]{"PROGRAMADA", "CONFIRMADA", "ATENDIDA", "CANCELADA", "NO_ASISTIO"}, new String[]{}));

            boxes.put("Cita", new UmlBox("Cita", null, cDom, 635, 440, 260,
                    new String[]{"- id_cita: int", "- fecha: Date / hora: Time", "- motivo_consulta: String", "- estado: EstadoCita", "- fecha_registro: DateTime"},
                    new String[]{"+ validarFechaFutura(): boolean", "+ cambiarEstado(estado): void", "+ cancelar(motivo): void"}));

            boxes.put("HistoriaClinica", new UmlBox("HistoriaClinica", "<<BCNF>>", cDom, 830, 660, 220,
                    new String[]{"- id_historia: int", "- id_paciente: int (UQ)", "- antecedentes / alergias"},
                    new String[]{}));

            boxes.put("ConsultaMedica", new UmlBox("ConsultaMedica", null, cDom, 635, 810, 270,
                    new String[]{"- id_consulta: int", "- fecha_atencion: DateTime", "- sintomas / diagnostico", "- tratamiento_recetado"},
                    new String[]{"+ emitirReceta(): String"}));

            // Capa de Contabilidad y Cobros (Derecha-arriba)
            boxes.put("CatalogoCosto", new UmlBox("CatalogoCosto", null, cCont, 1020, 80, 240,
                    new String[]{"- id_costo: int", "- nombre_concepto: String", "- monto_base: double", "- estado: boolean"},
                    new String[]{"+ obtenerTarifa(): double"}));

            boxes.put("EstadoCuenta", new UmlBox("EstadoCuenta", "<<enum>>", cCont, 1300, 80, 175,
                    new String[]{"PENDIENTE", "PAGADO_PARCIAL", "PAGADO", "ANULADO"}, new String[]{}));

            boxes.put("MetodoPago", new UmlBox("MetodoPago", "<<enum>>", cCont, 1300, 230, 175,
                    new String[]{"EFECTIVO", "TARJETA_DEBITO", "TARJETA_CREDITO", "TRANSFERENCIA", "SEGURO_MEDICO"}, new String[]{}));

            boxes.put("CuentaPorCobrar", new UmlBox("CuentaPorCobrar", null, cCont, 1020, 310, 250,
                    new String[]{"- id_cuenta: int", "- monto_total: double", "- saldo_pendiente: double", "- estado_pago: EstadoCuenta", "- fecha_emision: DateTime"},
                    new String[]{"+ calcularSaldo(): double", "+ registrarCobro(monto): boolean"}));

            boxes.put("Pago", new UmlBox("Pago", null, cCont, 1020, 520, 250,
                    new String[]{"- id_pago: int", "- monto_pagado: double", "- metodo_pago: MetodoPago", "- fecha_pago: DateTime", "- numero_comprobante: String"},
                    new String[]{"+ generarRecibo(): String"}));

            // Capa de Servicios y Controladores (Derecha-abajo)
            boxes.put("CitaService", new UmlBox("CitaService", null, cSrv, 1020, 740, 290,
                    new String[]{},
                    new String[]{"+ agendarCita(...): boolean", "+ verificarSolapamiento(...): boolean", "+ reprogramarCita(...): boolean", "+ cancelarCita(...): boolean", "+ listarCitasPorFiltros(Map): List"}));

            boxes.put("DashboardService", new UmlBox("DashboardService", null, cSrv, 1340, 740, 280,
                    new String[]{},
                    new String[]{"+ obtenerDistribucionPorSexo(): Map", "+ obtenerCitasPorEspecialidad(): Map", "+ obtenerDistribucionRangosEdad(): Map", "+ obtenerMedicosMasConsultados(): Map", "+ obtenerAtencionesPorMes(anio): Map"}));

            boxes.put("ConexionBD", new UmlBox("ConexionBD", "<<Singleton>>", cSrv, 1170, 915, 290,
                    new String[]{"- {static} instancia: ConexionBD", "- host / user / password / database", "- conexion: Connection"},
                    new String[]{"+ {static} getInstancia(): ConexionBD", "+ conectar() / desconectar()", "+ ejecutarConsulta / Actualizacion()"}));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.scale(zoom, zoom);

            // Título principal
            g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
            g2.setColor(UITheme.PRIMARY);
            g2.drawString("Diagrama de Clases UML — Sistema de Gestión de Citas Médicas (Clínica MEDNUR Equipetrol)", 30, 32);

            // Fondos de paquetes
            dibujarPaquete(g2, "Capa de Seguridad y Auditoría", 20, 50, 290, 570, new Color(248, 242, 252), new Color(155, 89, 182));
            dibujarPaquete(g2, "Capa de Dominio (Entidades de Negocio)", 330, 45, 740, 930, new Color(240, 247, 253), new Color(41, 128, 185));
            dibujarPaquete(g2, "Capa de Contabilidad y Cobros", 1000, 50, 500, 650, new Color(238, 250, 243), new Color(39, 174, 96));
            dibujarPaquete(g2, "Capa de Servicios y Controladores", 1000, 710, 640, 385, new Color(236, 249, 250), new Color(20, 145, 155));

            // Relaciones
            dibujarLinea(g2, "Medico", "Persona", "hereda", false);
            dibujarLinea(g2, "Paciente", "Persona", "hereda", false);
            dibujarLinea(g2, "Medico", "Especialidad", "N : 1", false);
            dibujarLinea(g2, "Medico", "HorarioAtencion", "1 *-- 1..*", false);
            dibujarLinea(g2, "Paciente", "Cita", "1 : 0..*", false);
            dibujarLinea(g2, "Medico", "Cita", "1 : 0..*", false);
            dibujarLinea(g2, "Cita", "ConsultaMedica", "1 : 0..1", false);
            dibujarLinea(g2, "Paciente", "HistoriaClinica", "1 : 1", false);
            dibujarLinea(g2, "Cita", "CuentaPorCobrar", "1 : 1 genera cargo", false);
            dibujarLinea(g2, "CatalogoCosto", "CuentaPorCobrar", "1 : 0..*", false);
            dibujarLinea(g2, "CuentaPorCobrar", "Pago", "1 *-- 0..*", false);
            dibujarLinea(g2, "Usuario", "RolUsuario", "tiene", true);
            dibujarLinea(g2, "Usuario", "Persona", "0..1 : 1", false);
            dibujarLinea(g2, "Cita", "LogAuditoria", "audita", true);
            dibujarLinea(g2, "CitaService", "ConexionBD", "usa", true);
            dibujarLinea(g2, "DashboardService", "ConexionBD", "usa", true);

            // Dibujar cajas encima de las líneas
            for (UmlBox b : boxes.values()) {
                dibujarCaja(g2, b);
            }
            g2.dispose();
        }

        private void dibujarPaquete(Graphics2D g2, String titulo, int x, int y, int w, int h, Color bg, Color border) {
            g2.setColor(bg);
            g2.fillRoundRect(x, y, w, h, 12, 12);
            g2.setColor(border);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x, y, w, h, 12, 12);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.drawString(titulo, x + 10, y + 18);
        }

        private void dibujarLinea(Graphics2D g2, String from, String to, String label, boolean dashed) {
            UmlBox a = boxes.get(from);
            UmlBox b = boxes.get(to);
            if (a == null || b == null) return;
            int x1 = a.x + a.w / 2, y1 = a.y + a.h / 2;
            int x2 = b.x + b.w / 2, y2 = b.y + b.h / 2;
            g2.setColor(new Color(90, 105, 120));
            if (dashed) {
                g2.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5, 5}, 0));
            } else {
                g2.setStroke(new BasicStroke(1.5f));
            }
            g2.drawLine(x1, y1, x2, y2);
            g2.setStroke(new BasicStroke(1f));
            if (label != null && !label.isEmpty()) {
                int mx = (x1 + x2) / 2;
                int my = (y1 + y2) / 2;
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                FontMetrics fm = g2.getFontMetrics();
                int tw = fm.stringWidth(label);
                g2.setColor(new Color(255, 255, 255, 220));
                g2.fillRect(mx - tw / 2 - 3, my - 10, tw + 6, 13);
                g2.setColor(new Color(55, 70, 85));
                g2.drawString(label, mx - tw / 2, my);
            }
        }

        private void dibujarCaja(Graphics2D g2, UmlBox b) {
            // Sombra suave
            g2.setColor(new Color(0, 0, 0, 22));
            g2.fillRoundRect(b.x + 3, b.y + 3, b.w, b.h, 8, 8);

            // Fondo blanco
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(b.x, b.y, b.w, b.h, 8, 8);

            int headerH = (b.estereotipo != null && !b.estereotipo.isEmpty()) ? 40 : 26;
            g2.setColor(b.headerColor);
            g2.fillRoundRect(b.x, b.y, b.w, headerH, 8, 8);
            g2.fillRect(b.x, b.y + headerH - 6, b.w, 6);

            g2.setColor(Color.WHITE);
            if (b.estereotipo != null && !b.estereotipo.isEmpty()) {
                g2.setFont(new Font("Segoe UI", Font.ITALIC, 10));
                FontMetrics fmE = g2.getFontMetrics();
                g2.drawString(b.estereotipo, b.x + (b.w - fmE.stringWidth(b.estereotipo)) / 2, b.y + 14);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fmN = g2.getFontMetrics();
                g2.drawString(b.nombre, b.x + (b.w - fmN.stringWidth(b.nombre)) / 2, b.y + 31);
            } else {
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fmN = g2.getFontMetrics();
                g2.drawString(b.nombre, b.x + (b.w - fmN.stringWidth(b.nombre)) / 2, b.y + 18);
            }

            // Atributos
            g2.setColor(UITheme.TEXT_DARK);
            g2.setFont(new Font("Consolas", Font.PLAIN, 11));
            int cy = b.y + headerH + 14;
            for (String attr : b.atributos) {
                g2.drawString(attr, b.x + 8, cy);
                cy += 15;
            }
            if (!b.metodos.isEmpty()) {
                if (!b.atributos.isEmpty()) {
                    g2.setColor(UITheme.BORDER_COLOR);
                    g2.drawLine(b.x, cy - 10, b.x + b.w, cy - 10);
                }
                g2.setColor(new Color(20, 80, 115));
                for (String m : b.metodos) {
                    g2.drawString(m, b.x + 8, cy);
                    cy += 15;
                }
            }

            // Borde
            g2.setColor(b.headerColor);
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawRoundRect(b.x, b.y, b.w, b.h, 8, 8);
        }
    }

    // ═══════════════════════════════════════════════════════════════
    // CANVAS 2: DIAGRAMA ER / ESTRUCTURA DE BASE DE DATOS (BCNF LIVE)
    // ═══════════════════════════════════════════════════════════════
    private static class ColInfo {
        final String name, type, key;
        ColInfo(String n, String t, String k) { name = n; type = t; key = k; }
    }

    private static class FkRel {
        final String fromTable, fromCol, toTable, toCol, constraint;
        FkRel(String ft, String fc, String tt, String tc, String c) {
            fromTable = ft; fromCol = fc; toTable = tt; toCol = tc; constraint = c;
        }
    }

    private static class ErCanvas extends JPanel {
        private double zoom = 1.0;
        private Map<String, List<ColInfo>> tablas = new LinkedHashMap<>();
        private List<FkRel> fks = new ArrayList<>();
        private final Map<String, Rectangle> boundsMap = new LinkedHashMap<>();
        private int baseW = 1650, baseH = 1100;

        ErCanvas() {
            setBackground(Color.WHITE);
        }

        void setSchema(Map<String, List<ColInfo>> tablas, List<FkRel> fks) {
            this.tablas = tablas;
            this.fks = fks;
            calcularPosiciones();
            setZoom(zoom);
        }

        void setZoom(double z) {
            this.zoom = z;
            setPreferredSize(new Dimension((int) (baseW * zoom), (int) (baseH * zoom)));
            revalidate();
            repaint();
        }

        private void calcularPosiciones() {
            boundsMap.clear();
            // Posición ordenada en cuadrícula de 5 columnas agrupando por lógica
            String[] ordenPreferido = {
                "rol_usuario", "usuario", "log_auditoria", "persona", "especialidad",
                "medico", "paciente", "horario_atencion", "estado_cita", "cita",
                "historia_clinica", "consulta_medica", "catalogo_costo", "estado_cuenta", "metodo_pago",
                "cuenta_por_cobrar", "pago"
            };
            List<String> orden = new ArrayList<>();
            for (String t : ordenPreferido) if (tablas.containsKey(t)) orden.add(t);
            for (String t : tablas.keySet()) if (!orden.contains(t)) orden.add(t);

            int cols = 5;
            int colW = 290, gapX = 35, gapY = 30;
            int[] colY = new int[cols];
            Arrays.fill(colY, 55);

            for (int i = 0; i < orden.size(); i++) {
                String tbl = orden.get(i);
                int c = i % cols;
                List<ColInfo> list = tablas.get(tbl);
                int h = 30 + list.size() * 15 + 10;
                int x = 30 + c * (colW + gapX);
                int y = colY[c];
                boundsMap.put(tbl, new Rectangle(x, y, colW, h));
                colY[c] += h + gapY;
            }
            int maxY = 600;
            for (int cy : colY) maxY = Math.max(maxY, cy);
            baseW = 30 + cols * (colW + gapX) + 30;
            baseH = maxY + 40;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.scale(zoom, zoom);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 17));
            g2.setColor(UITheme.PRIMARY);
            g2.drawString("Diagrama Entidad-Relación (BCNF) — db_mednur_equipetrol ("
                    + tablas.size() + " tablas, " + fks.size() + " llaves foráneas en vivo)", 30, 32);

            // Dibujar líneas de FK
            g2.setStroke(new BasicStroke(1.3f));
            for (FkRel fk : fks) {
                Rectangle r1 = boundsMap.get(fk.fromTable);
                Rectangle r2 = boundsMap.get(fk.toTable);
                if (r1 == null || r2 == null) continue;
                int x1 = r1.x + r1.width / 2, y1 = r1.y + r1.height / 2;
                int x2 = r2.x + r2.width / 2, y2 = r2.y + r2.height / 2;
                g2.setColor(new Color(140, 170, 195, 160));
                g2.drawLine(x1, y1, x2, y2);
            }

            // Dibujar tablas
            for (Map.Entry<String, Rectangle> e : boundsMap.entrySet()) {
                String tbl = e.getKey();
                Rectangle r = e.getValue();
                List<ColInfo> cols = tablas.get(tbl);

                Color hdr = colorPorTabla(tbl);
                g2.setColor(new Color(0, 0, 0, 18));
                g2.fillRoundRect(r.x + 3, r.y + 3, r.width, r.height, 8, 8);

                g2.setColor(Color.WHITE);
                g2.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);

                g2.setColor(hdr);
                g2.fillRoundRect(r.x, r.y, r.width, 26, 8, 8);
                g2.fillRect(r.x, r.y + 20, r.width, 6);

                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g2.drawString(tbl, r.x + 10, r.y + 18);

                g2.setFont(new Font("Consolas", Font.PLAIN, 11));
                int cy = r.y + 40;
                for (ColInfo c : cols) {
                    String badge = "PRI".equals(c.key) ? "[PK] " : ("MUL".equals(c.key) ? "[FK] " : ("UNI".equals(c.key) ? "[UQ] " : "     "));
                    if ("PRI".equals(c.key)) g2.setColor(new Color(180, 100, 0));
                    else if ("MUL".equals(c.key)) g2.setColor(new Color(20, 120, 130));
                    else g2.setColor(UITheme.TEXT_DARK);

                    String line = badge + c.name + " : " + acortarTipo(c.type);
                    g2.drawString(line, r.x + 8, cy);
                    cy += 15;
                }

                g2.setColor(hdr);
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawRoundRect(r.x, r.y, r.width, r.height, 8, 8);
            }
            g2.dispose();
        }

        private Color colorPorTabla(String t) {
            if (t.equals("rol_usuario") || t.equals("usuario") || t.equals("log_auditoria"))
                return new Color(108, 52, 131);
            if (t.equals("catalogo_costo") || t.equals("estado_cuenta") || t.equals("metodo_pago")
                    || t.equals("cuenta_por_cobrar") || t.equals("pago"))
                return new Color(30, 132, 73);
            return new Color(15, 61, 94);
        }

        private String acortarTipo(String t) {
            if (t == null) return "";
            return t.length() > 16 ? t.substring(0, 16) : t;
        }
    }
}
