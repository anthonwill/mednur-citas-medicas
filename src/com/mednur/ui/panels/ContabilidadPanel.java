package com.mednur.ui.panels;

import com.mednur.dao.ContabilidadDAO;
import com.mednur.dao.ContabilidadDAO.DetalleComprobante;
import com.mednur.dao.ContabilidadDAO.MovimientoLibroMayor;
import com.mednur.model.CatalogoCosto;
import com.mednur.model.CuentaPorCobrar;
import com.mednur.model.Pago;
import com.mednur.model.enums.MetodoPago;
import com.mednur.service.ContabilidadService;
import com.mednur.ui.UITheme;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.List;

/**
 * ContabilidadPanel — Gestión de Cuentas por Cobrar, Pagos, Comprobantes Oficiales,
 * Catálogo de Costos y Libro Mayor Contable.
 */
public class ContabilidadPanel extends JPanel {

    private final ContabilidadDAO contabilidadDAO = new ContabilidadDAO();
    private final ContabilidadService contabilidadService = new ContabilidadService();
    private final Runnable onDataChanged;

    // ── Sub-pestaña 1: Cuentas por Cobrar y Pagos ──
    private final DefaultTableModel modeloCuentas = new DefaultTableModel(
            new String[]{"ID Cuenta", "ID Cita", "Paciente", "Concepto", "Total (Bs)", "Saldo Pend. (Bs)", "Estado", "Emisión"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tablaCuentas = new JTable(modeloCuentas);

    private final DefaultTableModel modeloPagos = new DefaultTableModel(
            new String[]{"ID Pago", "ID Cuenta", "Monto (Bs)", "Método Pago", "Comprobante", "Fecha Pago"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tablaPagos = new JTable(modeloPagos);

    private final JComboBox<String> cmbEstado = new JComboBox<>(
            new String[]{"TODOS", "PENDIENTE", "PAGADO_PARCIAL", "PAGADO", "ANULADO"});

    // ── Sub-pestaña 2: Libro Mayor Contable ──
    private final DefaultTableModel modeloLibroMayor = new DefaultTableModel(
            new String[]{"Fecha / Hora", "Cuenta Contable", "Comprobante / Ref.", "Paciente", "Detalle / Glosa", "Debe (Bs)", "Haber (Bs)", "Saldo Acum. (Bs)"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tablaLibroMayor = new JTable(modeloLibroMayor);
    private final JComboBox<String> cmbCuentaMayor = new JComboBox<>(new String[]{
            "1101 - Cuentas por Cobrar Pacientes",
            "1102 - Caja y Bancos (Recaudación)",
            "4101 - Ingresos por Servicios Médicos",
            "TODAS LAS CUENTAS"
    });
    private final JLabel lblTotalesMayor = new JLabel("Totales — Debe: Bs 0.00 | Haber: Bs 0.00 | Saldo Final: Bs 0.00");

    public ContabilidadPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(8, 8));
        setBackground(UITheme.BG_LIGHT);
        setBorder(new EmptyBorder(8, 12, 12, 12));

        add(UITheme.crearEncabezadoPanel("Contabilidad, Cuentas por Cobrar, Comprobantes y Libro Mayor",
                "Capa de Contabilidad UML: CatalogoCosto -> CuentaPorCobrar *-- Pago (con Comprobante Oficial y Libro Mayor)"),
                BorderLayout.NORTH);

        JTabbedPane subTabs = new JTabbedPane();
        subTabs.setFont(UITheme.FONT_BOLD);
        subTabs.addTab("Cuentas por Cobrar y Comprobantes", crearTabCuentasYPagos());
        subTabs.addTab("Libro Mayor Contable", crearTabLibroMayor());
        add(subTabs, BorderLayout.CENTER);

        cargarDatos();
    }

    private JPanel crearTabCuentasYPagos() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBackground(UITheme.BG_LIGHT);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        toolbar.setBackground(Color.WHITE);
        toolbar.add(new JLabel("Estado Cuenta:"));
        toolbar.add(cmbEstado);

        JButton btnFiltrar = UITheme.crearBoton("Filtrar", UITheme.PRIMARY);
        btnFiltrar.addActionListener(e -> cargarDatos());
        toolbar.add(btnFiltrar);

        JButton btnCobrar = UITheme.crearBoton("$ Registrar Cobro / Pago", UITheme.SUCCESS);
        btnCobrar.addActionListener(e -> registrarCobroSeleccionado());
        toolbar.add(btnCobrar);

        JButton btnComprobante = UITheme.crearBoton("Ver Comprobante", UITheme.GOLD_BRIGHT);
        btnComprobante.addActionListener(e -> verComprobanteSeleccionado());
        toolbar.add(btnComprobante);

        JButton btnTarifas = UITheme.crearBoton("Catálogo de Costos", UITheme.ACCENT);
        btnTarifas.addActionListener(e -> abrirCatalogoCostos());
        toolbar.add(btnTarifas);

        UITheme.estilizarTabla(tablaCuentas);
        tablaCuentas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaCuentas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) cargarPagosDeCuentaSeleccionada();
        });

        UITheme.estilizarTabla(tablaPagos);
        tablaPagos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaPagos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) verComprobanteSeleccionado();
            }
        });

        JPanel panelPagos = new JPanel(new BorderLayout(4, 4));
        panelPagos.setBackground(UITheme.BG_LIGHT);
        JPanel hdrPagos = new JPanel(new BorderLayout());
        hdrPagos.setBackground(UITheme.BG_LIGHT);
        JLabel lblP = new JLabel("Abonos / Pagos Registrados (doble clic o botón 'Ver Comprobante' para ver recibo oficial):");
        lblP.setFont(UITheme.FONT_SUBTITLE);
        lblP.setForeground(UITheme.PRIMARY);
        lblP.setBorder(new EmptyBorder(4, 4, 4, 4));
        JButton btnVerTodosPagos = UITheme.crearBoton("Ver Todos los Pagos", UITheme.TEXT_MUTED);
        btnVerTodosPagos.addActionListener(e -> cargarTodosLosPagos());
        hdrPagos.add(lblP, BorderLayout.WEST);
        hdrPagos.add(btnVerTodosPagos, BorderLayout.EAST);

        panelPagos.add(hdrPagos, BorderLayout.NORTH);
        panelPagos.add(new JScrollPane(tablaPagos), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tablaCuentas), panelPagos);
        split.setResizeWeight(0.58);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearTabLibroMayor() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBackground(UITheme.BG_LIGHT);
        panel.setBorder(new EmptyBorder(6, 2, 2, 2));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        toolbar.setBackground(Color.WHITE);
        toolbar.add(new JLabel("Cuenta Contable del Libro Mayor:"));
        cmbCuentaMayor.setFont(UITheme.FONT_REGULAR);
        cmbCuentaMayor.setPreferredSize(new Dimension(300, 28));
        cmbCuentaMayor.addActionListener(e -> cargarLibroMayor());
        toolbar.add(cmbCuentaMayor);

        JButton btnAct = UITheme.crearBoton("Actualizar Libro Mayor", UITheme.PRIMARY);
        btnAct.addActionListener(e -> cargarLibroMayor());
        toolbar.add(btnAct);

        JButton btnCsv = UITheme.crearBoton("Exportar CSV", UITheme.SUCCESS);
        btnCsv.addActionListener(e -> exportarLibroMayorCSV());
        toolbar.add(btnCsv);

        UITheme.estilizarTabla(tablaLibroMayor);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 8));
        footer.setBackground(Color.WHITE);
        footer.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_COLOR, 1),
                new EmptyBorder(4, 10, 4, 10)));
        lblTotalesMayor.setFont(UITheme.FONT_SUBTITLE);
        lblTotalesMayor.setForeground(UITheme.PRIMARY);
        footer.add(lblTotalesMayor);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaLibroMayor), BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    public void cargarDatos() {
        try {
            modeloCuentas.setRowCount(0);
            String estado = (String) cmbEstado.getSelectedItem();
            List<CuentaPorCobrar> cuentas = contabilidadDAO.listarCuentas(estado);
            for (CuentaPorCobrar c : cuentas) {
                modeloCuentas.addRow(new Object[]{
                        c.getIdCuenta(),
                        c.getIdCita(),
                        c.getNombrePaciente(),
                        c.getNombreConcepto(),
                        String.format("%.2f", c.getMontoTotal()),
                        String.format("%.2f", c.getSaldoPendiente()),
                        c.getEstadoPago().name(),
                        c.getFechaEmision() != null ? c.getFechaEmision().toString().replace('T', ' ') : ""
                });
            }
            cargarTodosLosPagos();
            cargarLibroMayor();
        } catch (Exception ex) {
            UITheme.mostrarError(this, "Error al cargar cuentas por cobrar.", ex);
        }
    }

    private void cargarLibroMayor() {
        try {
            modeloLibroMayor.setRowCount(0);
            String filtro = (String) cmbCuentaMayor.getSelectedItem();
            List<MovimientoLibroMayor> movs = contabilidadDAO.listarLibroMayor(filtro);
            double totalDebe = 0.0;
            double totalHaber = 0.0;
            double ultimoSaldo = 0.0;
            for (MovimientoLibroMayor m : movs) {
                totalDebe += m.debe;
                totalHaber += m.haber;
                ultimoSaldo = m.saldoAcumulado;
                modeloLibroMayor.addRow(new Object[]{
                        m.fecha,
                        m.cuentaContable,
                        m.referencia,
                        m.paciente,
                        m.detalle,
                        m.debe > 0 ? String.format("%.2f", m.debe) : "",
                        m.haber > 0 ? String.format("%.2f", m.haber) : "",
                        String.format("%.2f", m.saldoAcumulado)
                });
            }
            String saldoTexto = (filtro != null && filtro.startsWith("TODAS"))
                    ? String.format("Movimientos: %d | Total Debe: Bs %.2f | Total Haber: Bs %.2f", movs.size(), totalDebe, totalHaber)
                    : String.format("Movimientos: %d | Total Debe: Bs %.2f | Total Haber: Bs %.2f | Saldo Final: Bs %.2f",
                            movs.size(), totalDebe, totalHaber, ultimoSaldo);
            lblTotalesMayor.setText(saldoTexto);
        } catch (Exception ex) {
            UITheme.mostrarError(this, "Error al cargar el Libro Mayor.", ex);
        }
    }

    private void cargarTodosLosPagos() {
        try {
            modeloPagos.setRowCount(0);
            for (Pago p : contabilidadDAO.listarTodosLosPagos()) {
                modeloPagos.addRow(new Object[]{
                        p.getIdPago(), p.getIdCuenta(), String.format("%.2f", p.getMontoPagado()),
                        p.getMetodoPago().name(), p.getNumeroComprobante(),
                        p.getFechaPago() != null ? p.getFechaPago().toString().replace('T', ' ') : ""
                });
            }
        } catch (Exception ex) {
            UITheme.mostrarError(this, "Error al cargar pagos.", ex);
        }
    }

    private void cargarPagosDeCuentaSeleccionada() {
        int row = tablaCuentas.getSelectedRow();
        if (row < 0) return;
        int idCuenta = (Integer) modeloCuentas.getValueAt(tablaCuentas.convertRowIndexToModel(row), 0);
        try {
            modeloPagos.setRowCount(0);
            for (Pago p : contabilidadDAO.listarPagosPorCuenta(idCuenta)) {
                modeloPagos.addRow(new Object[]{
                        p.getIdPago(), p.getIdCuenta(), String.format("%.2f", p.getMontoPagado()),
                        p.getMetodoPago().name(), p.getNumeroComprobante(),
                        p.getFechaPago() != null ? p.getFechaPago().toString().replace('T', ' ') : ""
                });
            }
        } catch (Exception ex) {
            UITheme.mostrarError(this, "Error al cargar pagos de la cuenta.", ex);
        }
    }

    private void verComprobanteSeleccionado() {
        int row = tablaPagos.getSelectedRow();
        if (row < 0) {
            UITheme.mostrarInfo(this, "Seleccione un pago en la tabla inferior para ver su comprobante oficial.");
            return;
        }
        int idPago = (Integer) modeloPagos.getValueAt(tablaPagos.convertRowIndexToModel(row), 0);
        mostrarDialogoComprobante(idPago);
    }

    private void mostrarDialogoComprobante(int idPago) {
        mostrarComprobantePorId(this, idPago);
    }

    /** Método reutilizable (desde Contabilidad y desde el menú de Consultas) para ver el Comprobante Contable Oficial */
    public static void mostrarComprobantePorId(Component parent, int idPago) {
        try {
            ContabilidadDAO dao = new ContabilidadDAO();
            DetalleComprobante d = dao.obtenerDetalleComprobante(idPago);
            if (d == null) {
                UITheme.mostrarInfo(parent, "No se encontró el detalle del pago #" + idPago);
                return;
            }

            String textoComprobante =
                    "==================================================================\n" +
                    "              CLÍNICA MEDNUR — SUCURSAL EQUIPETROL                \n" +
                    "             Santa Cruz de la Sierra, Bolivia                     \n" +
                    "             COMPROBANTE CONTABLE / RECIBO DE PAGO                \n" +
                    "==================================================================\n" +
                    String.format(" Nro. Comprobante : %s%n", d.numeroComprobante) +
                    String.format(" ID Pago / Cuenta : Pago #%d  |  Cuenta #%d  |  Cita #%d%n", d.idPago, d.idCuenta, d.idCita) +
                    String.format(" Fecha y Hora     : %s%n", d.fechaPago) +
                    String.format(" Registrado por   : %s%n", d.cajero) +
                    "------------------------------------------------------------------\n" +
                    " DATOS DEL PACIENTE Y GLOSA\n" +
                    String.format(" Paciente         : %s (CI: %s)%n", d.pacienteNombre, d.pacienteCI) +
                    String.format(" Historia Clínica : %s%n", d.historiaClinica) +
                    String.format(" Médico / Espec.  : Dr./Dra. %s (%s)%n", d.medicoNombre, d.especialidad) +
                    String.format(" Glosa            : Cobro por %s vía %s%n", d.concepto, d.metodoPago) +
                    "------------------------------------------------------------------\n" +
                    " ASIENTO CONTABLE (PARTIDA DOBLE)\n" +
                    String.format(" %-38s %11s %11s%n", "Cuenta Contable", "DEBE (Bs)", "HABER (Bs)") +
                    " ----------------------------------------------------------------\n" +
                    String.format(" %-38s %11.2f %11s%n", "1102 - Caja y Bancos (" + d.metodoPago + ")", d.montoPagado, "-") +
                    String.format(" %-38s %11s %11.2f%n", "1101 - Cuentas por Cobrar Pacientes", "-", d.montoPagado) +
                    " ----------------------------------------------------------------\n" +
                    String.format(" %-38s %11.2f %11.2f%n", "TOTALES CUADRADOS (Bs):", d.montoPagado, d.montoPagado) +
                    "------------------------------------------------------------------\n" +
                    String.format(" Monto Total Cuenta : Bs %,.2f%n", d.montoTotalCuenta) +
                    String.format(" Saldo Pendiente    : Bs %,.2f  (%s)%n", d.saldoPendienteCuenta, d.estadoCuenta) +
                    "==================================================================\n" +
                    "         Gracias por confiar en Clínica MEDNUR Equipetrol         \n" +
                    "==================================================================\n";

            JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(parent),
                    "Comprobante Contable — " + d.numeroComprobante, Dialog.ModalityType.APPLICATION_MODAL);
            dlg.setSize(650, 560);
            dlg.setLocationRelativeTo(parent);

            JTextArea area = new JTextArea(textoComprobante);
            area.setFont(new Font("Consolas", Font.PLAIN, 13));
            area.setEditable(false);
            area.setBackground(new Color(252, 253, 255));
            area.setBorder(new EmptyBorder(12, 14, 12, 14));

            JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
            JButton btnImprimir = UITheme.crearBoton("Imprimir", UITheme.PRIMARY);
            btnImprimir.addActionListener(e -> {
                try { area.print(); }
                catch (Exception ex) { UITheme.mostrarError(dlg, "No se pudo imprimir el comprobante.", ex); }
            });

            JButton btnGuardarTxt = UITheme.crearBoton("Guardar .TXT", UITheme.MINT);
            btnGuardarTxt.addActionListener(e -> {
                JFileChooser fc = new JFileChooser();
                fc.setSelectedFile(new File("comprobante_" + d.numeroComprobante + ".txt"));
                if (fc.showSaveDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                    try (PrintWriter pw = new PrintWriter(new FileWriter(fc.getSelectedFile()))) {
                        pw.print(textoComprobante);
                        UITheme.mostrarInfo(dlg, "Comprobante guardado en:\n" + fc.getSelectedFile().getAbsolutePath());
                    } catch (Exception ex) {
                        UITheme.mostrarError(dlg, "No se pudo guardar el archivo.", ex);
                    }
                }
            });

            JButton btnCerrar = UITheme.crearBoton("Cerrar", UITheme.TEXT_MUTED);
            btnCerrar.addActionListener(e -> dlg.dispose());

            btns.add(btnImprimir);
            btns.add(btnGuardarTxt);
            btns.add(btnCerrar);

            dlg.setLayout(new BorderLayout());
            dlg.add(new JScrollPane(area), BorderLayout.CENTER);
            dlg.add(btns, BorderLayout.SOUTH);
            dlg.setVisible(true);
        } catch (Exception ex) {
            UITheme.mostrarError(parent, "Error al generar el comprobante.", ex);
        }
    }

    private void registrarCobroSeleccionado() {
        int row = tablaCuentas.getSelectedRow();
        if (row < 0) {
            UITheme.mostrarInfo(this, "Seleccione una cuenta por cobrar de la tabla.");
            return;
        }
        int mRow = tablaCuentas.convertRowIndexToModel(row);
        int idCuenta = (Integer) modeloCuentas.getValueAt(mRow, 0);
        String saldoStr = modeloCuentas.getValueAt(mRow, 5).toString().replace(',', '.');

        JTextField txtMonto = new JTextField(saldoStr);
        JComboBox<MetodoPago> cmbMetodo = new JComboBox<>(MetodoPago.values());
        JTextField txtComp = new JTextField();

        JPanel p = new JPanel(new GridLayout(3, 2, 8, 8));
        p.add(new JLabel("Monto a Pagar (Bs):")); p.add(txtMonto);
        p.add(new JLabel("Método de Pago:")); p.add(cmbMetodo);
        p.add(new JLabel("Nro. Comprobante (opcional):")); p.add(txtComp);

        int res = JOptionPane.showConfirmDialog(this, p, "Registrar Pago — Cuenta #" + idCuenta, JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                double monto = Double.parseDouble(txtMonto.getText().trim().replace(',', '.'));
                MetodoPago metodo = (MetodoPago) cmbMetodo.getSelectedItem();
                Pago pago = contabilidadService.registrarPago(idCuenta, monto, metodo, txtComp.getText());
                cargarDatos();
                if (onDataChanged != null) onDataChanged.run();
                mostrarDialogoComprobante(pago.getIdPago());
            } catch (Exception ex) {
                UITheme.mostrarError(this, "No se pudo registrar el pago.", ex);
            }
        }
    }

    private void abrirCatalogoCostos() {
        try {
            JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this),
                    "Catálogo de Costos y Tarifas (Bs)", Dialog.ModalityType.APPLICATION_MODAL);
            dlg.setSize(680, 420);
            dlg.setLocationRelativeTo(this);

            DefaultTableModel modCat = new DefaultTableModel(
                    new String[]{"ID", "Concepto", "Tarifa Base (Bs)", "Descripción", "Estado"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
            JTable tblCat = new JTable(modCat);
            UITheme.estilizarTabla(tblCat);

            Runnable recargarCat = () -> {
                try {
                    modCat.setRowCount(0);
                    for (CatalogoCosto cc : contabilidadDAO.listarCatalogoCostos()) {
                        modCat.addRow(new Object[]{
                                cc.getIdCosto(), cc.getNombreConcepto(),
                                String.format("%.2f", cc.getMontoBase()),
                                cc.getDescripcion(), cc.isEstado() ? "ACTIVO" : "INACTIVO"
                        });
                    }
                } catch (Exception ex) {
                    UITheme.mostrarError(dlg, "Error al cargar catálogo.", ex);
                }
            };
            recargarCat.run();

            JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton btnNuevo = UITheme.crearBoton("+ Nuevo Concepto", UITheme.SUCCESS);
            btnNuevo.addActionListener(e -> {
                JTextField tNom = new JTextField();
                JTextField tMon = new JTextField("250.00");
                JTextField tDes = new JTextField();
                JPanel fp = new JPanel(new GridLayout(3, 2, 6, 6));
                fp.add(new JLabel("Concepto:")); fp.add(tNom);
                fp.add(new JLabel("Monto Base (Bs):")); fp.add(tMon);
                fp.add(new JLabel("Descripción:")); fp.add(tDes);
                if (JOptionPane.showConfirmDialog(dlg, fp, "Nuevo Costo", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                    try {
                        contabilidadDAO.insertarCosto(new CatalogoCosto(0, tNom.getText().trim(),
                                Double.parseDouble(tMon.getText().trim()), tDes.getText().trim(), true));
                        recargarCat.run();
                    } catch (Exception ex) {
                        UITheme.mostrarError(dlg, "Error al guardar concepto.", ex);
                    }
                }
            });
            JButton btnCerrar = UITheme.crearBoton("Cerrar", UITheme.TEXT_MUTED);
            btnCerrar.addActionListener(e -> dlg.dispose());
            btns.add(btnNuevo);
            btns.add(btnCerrar);

            dlg.setLayout(new BorderLayout(6, 6));
            dlg.add(new JScrollPane(tblCat), BorderLayout.CENTER);
            dlg.add(btns, BorderLayout.SOUTH);
            dlg.setVisible(true);
        } catch (Exception ex) {
            UITheme.mostrarError(this, "Error al abrir catálogo de costos.", ex);
        }
    }

    private void exportarLibroMayorCSV() {
        if (tablaLibroMayor.getRowCount() == 0) {
            UITheme.mostrarInfo(this, "No hay movimientos en el Libro Mayor para exportar.");
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("libro_mayor_mednur.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (PrintWriter pw = new PrintWriter(new FileWriter(fc.getSelectedFile()))) {
            int cols = tablaLibroMayor.getColumnCount();
            for (int c = 0; c < cols; c++) {
                pw.print("\"" + tablaLibroMayor.getColumnName(c) + "\"");
                if (c < cols - 1) pw.print(",");
            }
            pw.println();
            for (int r = 0; r < tablaLibroMayor.getRowCount(); r++) {
                for (int c = 0; c < cols; c++) {
                    Object v = tablaLibroMayor.getValueAt(r, c);
                    String s = (v == null) ? "" : v.toString().replace("\"", "\"\"");
                    pw.print("\"" + s + "\"");
                    if (c < cols - 1) pw.print(",");
                }
                pw.println();
            }
            UITheme.mostrarInfo(this, "Libro Mayor exportado en:\n" + fc.getSelectedFile().getAbsolutePath());
        } catch (Exception ex) {
            UITheme.mostrarError(this, "Error al exportar Libro Mayor.", ex);
        }
    }
}
