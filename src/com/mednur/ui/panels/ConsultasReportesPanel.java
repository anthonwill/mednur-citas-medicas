package com.mednur.ui.panels;

import com.mednur.dao.ConsultaReporteDAO;
import com.mednur.dao.ConsultaReporteDAO.ResultadoTabla;
import com.mednur.dao.ContabilidadDAO;
import com.mednur.dao.ContabilidadDAO.MovimientoLibroMayor;
import com.mednur.model.Pago;
import com.mednur.ui.UITheme;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.List;

/**
 * ConsultasReportesPanel — Interfaz interactiva para ejecutar directamente en MySQL:
 *   - Las 10 Consultas Operativas Obligatorias
 *   - Los 7 Reportes Obligatorios (con exportación a CSV)
 *   - Selector de Diagramas PDF (Diagrama de Clases y Diagrama de Base de Datos)
 *   - Accesos rápidos contables (Ver Libro Mayor y Ver Comprobante)
 */
public class ConsultasReportesPanel extends JPanel {

    private static final String PDF_CLASES = "recursos/diagramas/Diagrama_Clases_MEDNUR.pdf";
    private static final String PDF_BD     = "recursos/diagramas/Diagrama_Base_Datos_MEDNUR.pdf";

    private final ConsultaReporteDAO dao = new ConsultaReporteDAO();
    private final ContabilidadDAO contabilidadDAO = new ContabilidadDAO();

    private static final String[] NOMBRES_CONSULTAS = {
        "1. Consulta general de registros (Todas las citas)",
        "2. Consulta individual por clave primaria (ID Cita)",
        "3. Consulta por múltiples criterios (Especialidad + Fechas)",
        "4. Consulta de registros ACTIVOS (Citas programadas/confirmadas)",
        "5. Consulta de registros INACTIVOS (Canceladas / No asistió)",
        "6. Consulta con 7 tablas relacionadas (JOIN completo)",
        "7. Consulta con funciones agregadas (COUNT, SUM, AVG, MIN, MAX)",
        "8. Consulta con funciones de fecha (DATEDIFF, TIMESTAMPDIFF, DATE_FORMAT)",
        "9. Consulta con subconsultas (Pacientes sobre el promedio facturado)",
        "10. Consulta con ordenamientos y filtros avanzados (Cuentas y % pagado)"
    };

    private static final String[] NOMBRES_REPORTES = {
        "1. Reporte general del sistema (Resumen ejecutivo MEDNUR)",
        "2. Reporte filtrado por fechas (Rango de fechas)",
        "3. Reporte resumido con agrupaciones (GROUP BY / HAVING por Médico)",
        "4. Reporte detallado por entidad principal (Pacientes + Historia)",
        "5. Reporte de registros históricos (Consultas médicas atendidas)",
        "6. Top 10 registros de mayor frecuencia o relevancia (Pacientes Top 10)",
        "7. Reporte de alertas (Citas pendientes/confirmadas y cuentas con saldo)"
    };

    public ConsultasReportesPanel() {
        setLayout(new BorderLayout(8, 8));
        setBackground(UITheme.BG_LIGHT);
        setBorder(new EmptyBorder(8, 12, 12, 12));

        // Encabezado + barra destacada de Diagramas PDF y Consultas Contables
        JPanel northWrap = new JPanel(new BorderLayout(0, 6));
        northWrap.setBackground(UITheme.BG_LIGHT);
        northWrap.add(UITheme.crearEncabezadoPanel("Consultas Operativas, Reportes, Diagramas PDF y Contabilidad",
                "Ejecución directa contra MySQL 8.0, apertura de Diagramas PDF oficiales, Libro Mayor y Comprobantes"),
                BorderLayout.NORTH);

        JPanel barraEspecial = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 7));
        barraEspecial.setBackground(Color.WHITE);
        barraEspecial.setBorder(new CompoundBorder(
                new LineBorder(UITheme.GOLD, 1, true),
                new EmptyBorder(2, 8, 2, 8)));

        JLabel lblDiag = new JLabel("Diagramas Oficiales (PDF):");
        lblDiag.setFont(UITheme.FONT_BOLD);
        lblDiag.setForeground(UITheme.PRIMARY);
        barraEspecial.add(lblDiag);

        JButton btnDiagClases = UITheme.crearBoton("Ver Diagrama de Clases", UITheme.GOLD_BRIGHT);
        btnDiagClases.addActionListener(e -> abrirDiagramaPDF(PDF_CLASES, "Diagrama de Clases"));
        barraEspecial.add(btnDiagClases);

        JButton btnDiagBD = UITheme.crearBoton("Ver Diagrama de Base de Datos", UITheme.GOLD_BRIGHT);
        btnDiagBD.addActionListener(e -> abrirDiagramaPDF(PDF_BD, "Diagrama de Base de Datos"));
        barraEspecial.add(btnDiagBD);

        barraEspecial.add(new JSeparator(SwingConstants.VERTICAL));

        JLabel lblCont = new JLabel("Consultas Contables:");
        lblCont.setFont(UITheme.FONT_BOLD);
        lblCont.setForeground(UITheme.PRIMARY);
        barraEspecial.add(lblCont);

        JButton btnLibroMayor = UITheme.crearBoton("Ver Libro Mayor", UITheme.MINT);
        btnLibroMayor.addActionListener(e -> abrirDialogoLibroMayor());
        barraEspecial.add(btnLibroMayor);

        JButton btnComprobante = UITheme.crearBoton("Ver Comprobante", UITheme.PRIMARY);
        btnComprobante.addActionListener(e -> abrirSelectorComprobante());
        barraEspecial.add(btnComprobante);

        northWrap.add(barraEspecial, BorderLayout.SOUTH);
        add(northWrap, BorderLayout.NORTH);

        JTabbedPane subTabs = new JTabbedPane();
        subTabs.setFont(UITheme.FONT_BOLD);
        subTabs.addTab("10 Consultas Operativas SQL", crearSubPanel(true));
        subTabs.addTab("7 Reportes Obligatorios", crearSubPanel(false));

        add(subTabs, BorderLayout.CENTER);
    }

    /** Abre un archivo PDF externo de forma segura validando file.exists() y capturando cualquier excepción */
    private void abrirDiagramaPDF(String rutaRelativa, String nombreDiagrama) {
        try {
            File file = new File(rutaRelativa);
            if (!file.exists()) {
                JOptionPane.showMessageDialog(this,
                        "No se encontró el archivo del " + nombreDiagrama + ":\n" + file.getAbsolutePath(),
                        "Archivo no encontrado — MEDNUR", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!Desktop.isDesktopSupported()) {
                JOptionPane.showMessageDialog(this,
                        "El entorno actual no soporta apertura automática de PDFs.\nRuta: " + file.getAbsolutePath(),
                        "Aviso — MEDNUR", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            Desktop.getDesktop().open(file);
        } catch (Exception ex) {
            UITheme.mostrarError(this, "No se pudo abrir el " + nombreDiagrama + " (" + rutaRelativa + ").", ex);
        }
    }

    private void abrirDialogoLibroMayor() {
        try {
            JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this),
                    "Consulta Contable — Libro Mayor (MEDNUR Equipetrol)", Dialog.ModalityType.APPLICATION_MODAL);
            dlg.setSize(1020, 560);
            dlg.setLocationRelativeTo(this);

            DefaultTableModel mod = new DefaultTableModel(
                    new String[]{"Fecha / Hora", "Cuenta Contable", "Comprobante / Ref.", "Paciente", "Glosa / Detalle", "Debe (Bs)", "Haber (Bs)", "Saldo Acum. (Bs)"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
            JTable tbl = new JTable(mod);
            UITheme.estilizarTabla(tbl);

            JComboBox<String> cmbCta = new JComboBox<>(new String[]{
                    "1101 - Cuentas por Cobrar Pacientes",
                    "1102 - Caja y Bancos (Recaudación)",
                    "4101 - Ingresos por Servicios Médicos",
                    "TODAS LAS CUENTAS"
            });
            JLabel lblTot = new JLabel();
            lblTot.setFont(UITheme.FONT_SUBTITLE);
            lblTot.setForeground(UITheme.PRIMARY);

            Runnable cargar = () -> {
                try {
                    mod.setRowCount(0);
                    String filtro = (String) cmbCta.getSelectedItem();
                    List<MovimientoLibroMayor> movs = contabilidadDAO.listarLibroMayor(filtro);
                    double totD = 0, totH = 0, ultSaldo = 0;
                    for (MovimientoLibroMayor m : movs) {
                        totD += m.debe; totH += m.haber; ultSaldo = m.saldoAcumulado;
                        mod.addRow(new Object[]{
                                m.fecha, m.cuentaContable, m.referencia, m.paciente, m.detalle,
                                m.debe > 0 ? String.format("%.2f", m.debe) : "",
                                m.haber > 0 ? String.format("%.2f", m.haber) : "",
                                String.format("%.2f", m.saldoAcumulado)
                        });
                    }
                    lblTot.setText(String.format("Movimientos: %d  |  Total Debe: Bs %.2f  |  Total Haber: Bs %.2f  |  Saldo: Bs %.2f",
                            movs.size(), totD, totH, ultSaldo));
                } catch (Exception ex) {
                    UITheme.mostrarError(dlg, "Error al consultar Libro Mayor.", ex);
                }
            };
            cmbCta.addActionListener(e -> cargar.run());
            cargar.run();

            JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
            top.setBackground(Color.WHITE);
            top.add(new JLabel("Cuenta Contable:"));
            top.add(cmbCta);
            JButton btnRef = UITheme.crearBoton("Actualizar", UITheme.MINT);
            btnRef.addActionListener(e -> cargar.run());
            top.add(btnRef);

            JPanel foot = new JPanel(new BorderLayout());
            foot.setBorder(new EmptyBorder(8, 12, 8, 12));
            foot.setBackground(Color.WHITE);
            foot.add(lblTot, BorderLayout.WEST);
            JButton btnCerrar = UITheme.crearBoton("Cerrar", UITheme.PRIMARY);
            btnCerrar.addActionListener(e -> dlg.dispose());
            foot.add(btnCerrar, BorderLayout.EAST);

            dlg.setLayout(new BorderLayout(6, 6));
            dlg.add(top, BorderLayout.NORTH);
            dlg.add(new JScrollPane(tbl), BorderLayout.CENTER);
            dlg.add(foot, BorderLayout.SOUTH);
            dlg.setVisible(true);
        } catch (Exception ex) {
            UITheme.mostrarError(this, "No se pudo abrir el Libro Mayor.", ex);
        }
    }

    private void abrirSelectorComprobante() {
        try {
            List<Pago> pagos = contabilidadDAO.listarTodosLosPagos();
            if (pagos.isEmpty()) {
                UITheme.mostrarInfo(this, "No existen pagos registrados para emitir comprobantes.");
                return;
            }
            String[] opciones = new String[pagos.size()];
            for (int i = 0; i < pagos.size(); i++) {
                Pago p = pagos.get(i);
                opciones[i] = String.format("Pago #%d | %s | Cuenta #%d | Bs %.2f (%s)",
                        p.getIdPago(), p.getNumeroComprobante(), p.getIdCuenta(),
                        p.getMontoPagado(), p.getMetodoPago().name());
            }
            String sel = (String) JOptionPane.showInputDialog(this,
                    "Seleccione el pago del cual desea ver el Comprobante Contable:",
                    "Ver Comprobante — MEDNUR", JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
            if (sel == null) return;
            for (int i = 0; i < opciones.length; i++) {
                if (opciones[i].equals(sel)) {
                    ContabilidadPanel.mostrarComprobantePorId(this, pagos.get(i).getIdPago());
                    return;
                }
            }
        } catch (Exception ex) {
            UITheme.mostrarError(this, "No se pudo listar los comprobantes.", ex);
        }
    }

    private JPanel crearSubPanel(boolean esConsultas) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(UITheme.BG_LIGHT);
        panel.setBorder(new EmptyBorder(8, 4, 4, 4));

        JComboBox<String> cmbSelector = new JComboBox<>(esConsultas ? NOMBRES_CONSULTAS : NOMBRES_REPORTES);
        cmbSelector.setFont(UITheme.FONT_REGULAR);
        cmbSelector.setPreferredSize(new Dimension(490, 28));

        JTextField txtParam1 = new JTextField(esConsultas ? "1" : "2026-01-01", 10);
        JTextField txtParam2 = new JTextField(esConsultas ? "2026-01-01" : "2026-12-31", 10);
        JTextField txtParam3 = new JTextField(esConsultas ? "2026-12-31" : "", 10);

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        controles.setBackground(Color.WHITE);
        controles.add(new JLabel(esConsultas ? "Consulta:" : "Reporte:"));
        controles.add(cmbSelector);
        controles.add(new JLabel(esConsultas ? "ID/Espec.:" : "Desde:"));
        controles.add(txtParam1);
        controles.add(new JLabel(esConsultas ? "Desde:" : "Hasta:"));
        controles.add(txtParam2);
        controles.add(new JLabel(esConsultas ? "Hasta:" : "Filtro Pac.:"));
        controles.add(txtParam3);

        DefaultTableModel modelo = new DefaultTableModel() {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = new JTable(modelo);
        UITheme.estilizarTabla(tabla);

        JLabel lblEstado = new JLabel("Seleccione una opción y pulse Ejecutar.");
        lblEstado.setFont(UITheme.FONT_BOLD);
        lblEstado.setForeground(UITheme.PRIMARY);

        JTextArea txtSQL = new JTextArea(4, 80);
        txtSQL.setFont(new Font("Consolas", Font.PLAIN, 12));
        txtSQL.setEditable(false);
        txtSQL.setLineWrap(true);
        txtSQL.setWrapStyleWord(true);
        txtSQL.setBackground(new Color(248, 250, 252));

        Runnable ejecutar = () -> {
            int num = cmbSelector.getSelectedIndex() + 1;
            try {
                ResultadoTabla res = esConsultas
                        ? dao.ejecutarConsultaOperativa(num, txtParam1.getText(), txtParam2.getText(), txtParam3.getText())
                        : dao.ejecutarReporte(num, txtParam1.getText(), txtParam2.getText(), txtParam3.getText());
                modelo.setDataVector(res.filas.toArray(new Object[0][]), res.columnas);
                UITheme.aplicarHeaderEstilo(tabla);
                lblEstado.setText(res.titulo + "  |  Filas: " + res.filas.size() + "  |  Tiempo SQL: " + res.tiempoMs + " ms");
                txtSQL.setText(res.sqlUsado);
            } catch (Exception ex) {
                UITheme.mostrarError(panel, "Error ejecutando SQL.", ex);
            }
        };

        JButton btnEjecutar = UITheme.crearBoton(esConsultas ? "Ejecutar Consulta SQL" : "Generar Reporte", UITheme.MINT);
        btnEjecutar.addActionListener(e -> ejecutar.run());
        controles.add(btnEjecutar);

        JButton btnCSV = UITheme.crearBoton("Exportar CSV", UITheme.PRIMARY);
        btnCSV.addActionListener(e -> exportarTablaCSV(panel, tabla, cmbSelector.getSelectedIndex() + 1, esConsultas));
        controles.add(btnCSV);

        JPanel centro = new JPanel(new BorderLayout(4, 6));
        centro.setBackground(UITheme.BG_LIGHT);
        centro.add(lblEstado, BorderLayout.NORTH);
        centro.add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel sqlBox = new JPanel(new BorderLayout(2, 2));
        sqlBox.setBackground(UITheme.BG_LIGHT);
        sqlBox.add(new JLabel("Sentencia SQL ejecutada:"), BorderLayout.NORTH);
        sqlBox.add(new JScrollPane(txtSQL), BorderLayout.CENTER);
        centro.add(sqlBox, BorderLayout.SOUTH);

        panel.add(controles, BorderLayout.NORTH);
        panel.add(centro, BorderLayout.CENTER);

        // Ejecutar la primera por defecto al cargar
        ejecutar.run();
        return panel;
    }

    private void exportarTablaCSV(Component parent, JTable tabla, int numero, boolean esConsulta) {
        if (tabla.getRowCount() == 0) {
            UITheme.mostrarInfo(parent, "No hay filas para exportar.");
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File((esConsulta ? "consulta_" : "reporte_") + numero + "_mednur.csv"));
        if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;

        try (PrintWriter pw = new PrintWriter(new FileWriter(fc.getSelectedFile()))) {
            int cols = tabla.getColumnCount();
            for (int c = 0; c < cols; c++) {
                pw.print("\"" + tabla.getColumnName(c) + "\"");
                if (c < cols - 1) pw.print(",");
            }
            pw.println();
            for (int r = 0; r < tabla.getRowCount(); r++) {
                for (int c = 0; c < cols; c++) {
                    Object v = tabla.getValueAt(r, c);
                    String s = (v == null) ? "" : v.toString().replace("\"", "\"\"");
                    pw.print("\"" + s + "\"");
                    if (c < cols - 1) pw.print(",");
                }
                pw.println();
            }
            UITheme.mostrarInfo(parent, "Archivo CSV exportado en:\n" + fc.getSelectedFile().getAbsolutePath());
        } catch (Exception ex) {
            UITheme.mostrarError(parent, "Error al exportar CSV.", ex);
        }
    }
}
