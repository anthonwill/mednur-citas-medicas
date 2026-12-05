package com.mednur.ui.panels;

import com.mednur.service.DashboardService;
import com.mednur.ui.UITheme;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.text.DecimalFormat;
import java.time.Year;
import java.util.Map;

/**
 * DashboardPanel — Dashboard Estadístico con 5 Gráficos Obligatorios en JFreeChart.
 * Todos los gráficos consultan directamente a MySQL vía DashboardService y se actualizan
 * automáticamente al modificar datos o pulsar "Actualizar Estadísticas".
 *
 * Gráficos incluidos:
 *   1. Torta (Pie Chart): Distribución de Pacientes por Sexo
 *   2. Torta (Pie Chart): Distribución de Citas por Especialidad Médica
 *   3. Barras / Histograma: Distribución de Pacientes por Rangos de Edad
 *   4. Estadística libre N.º 1 (Barras Horizontales): Médicos con Mayor Cantidad de Citas
 *   5. Estadística libre N.º 2 (Líneas con Puntos): Evolución Mensual de Atenciones / Citas
 */
public class DashboardPanel extends JPanel {

    private final DashboardService dashboardService = new DashboardService();
    private final JPanel kpiBar = new JPanel(new GridLayout(1, 6, 10, 10));
    private final JPanel chartsContainer = new JPanel();

    private static final Color[] PALETA = {
        new Color(15, 61, 94),
        new Color(20, 145, 155),
        new Color(46, 134, 193),
        new Color(230, 126, 34),
        new Color(39, 174, 96),
        new Color(142, 68, 173),
        new Color(231, 76, 60)
    };

    public DashboardPanel() {
        setLayout(new BorderLayout(8, 8));
        setBackground(UITheme.BG_LIGHT);
        setBorder(new EmptyBorder(8, 12, 12, 12));

        // Encabezado + botón refrescar
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(UITheme.BG_LIGHT);
        top.add(UITheme.crearEncabezadoPanel(
                "Dashboard Estadístico — Clínica MEDNUR Equipetrol",
                "Visualización en tiempo real desde MySQL 8.0 (5 gráficos obligatorios JFreeChart)"),
                BorderLayout.WEST);

        JButton btnRefrescar = UITheme.crearBoton("Actualizar Estadísticas", UITheme.ACCENT);
        btnRefrescar.addActionListener(e -> recargarDatos());
        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnWrap.setBackground(UITheme.BG_LIGHT);
        btnWrap.add(btnRefrescar);
        top.add(btnWrap, BorderLayout.EAST);

        // Barra de KPIs
        kpiBar.setBackground(UITheme.BG_LIGHT);
        kpiBar.setBorder(new EmptyBorder(4, 0, 8, 0));

        JPanel northWrap = new JPanel(new BorderLayout());
        northWrap.setBackground(UITheme.BG_LIGHT);
        northWrap.add(top, BorderLayout.NORTH);
        northWrap.add(kpiBar, BorderLayout.SOUTH);
        add(northWrap, BorderLayout.NORTH);

        // Contenedor scrollable de gráficos (3 filas x 2 columnas, el 5to ocupa ancho amplio)
        chartsContainer.setLayout(new GridBagLayout());
        chartsContainer.setBackground(UITheme.BG_LIGHT);

        JScrollPane scroll = new JScrollPane(chartsContainer);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        add(scroll, BorderLayout.CENTER);

        recargarDatos();
    }

    public void recargarDatos() {
        try {
            cargarKPIs();
            cargarGraficos();
            revalidate();
            repaint();
        } catch (Exception ex) {
            UITheme.mostrarError(this, "Error al cargar estadísticas del Dashboard.", ex);
        }
    }

    private void cargarKPIs() throws Exception {
        kpiBar.removeAll();
        Map<String, String> kpis = dashboardService.obtenerKPIs();
        Color[] colores = {
            UITheme.PRIMARY, UITheme.ACCENT, new Color(41, 128, 185),
            UITheme.WARNING, UITheme.SUCCESS, UITheme.DANGER
        };
        int idx = 0;
        for (Map.Entry<String, String> e : kpis.entrySet()) {
            JPanel card = new JPanel(new BorderLayout(4, 4));
            card.setBackground(Color.WHITE);
            Color c = colores[idx % colores.length];
            card.setBorder(new CompoundBorder(
                    new LineBorder(UITheme.BORDER_COLOR, 1, true),
                    new EmptyBorder(10, 12, 10, 12)));

            JPanel stripe = new JPanel();
            stripe.setBackground(c);
            stripe.setPreferredSize(new Dimension(4, 38));
            card.add(stripe, BorderLayout.WEST);

            JPanel txt = new JPanel(new GridLayout(2, 1));
            txt.setBackground(Color.WHITE);
            txt.setBorder(new EmptyBorder(0, 8, 0, 0));
            JLabel lblTitulo = new JLabel(e.getKey());
            lblTitulo.setFont(UITheme.FONT_SMALL);
            lblTitulo.setForeground(UITheme.TEXT_MUTED);
            JLabel lblVal = new JLabel(e.getValue());
            lblVal.setFont(new Font("Segoe UI", Font.BOLD, 16));
            lblVal.setForeground(c);
            txt.add(lblTitulo);
            txt.add(lblVal);

            card.add(txt, BorderLayout.CENTER);
            kpiBar.add(card);
            idx++;
        }
    }

    private void cargarGraficos() throws Exception {
        chartsContainer.removeAll();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 0.5;
        gbc.weighty = 0.35;

        // 1. Gráfico Torta 1: Distribución de Pacientes por Sexo
        JPanel g1 = envolverGrafico(crearGraficoTorta(
                "1. Distribución de Pacientes por Sexo",
                dashboardService.obtenerDistribucionPorSexo()));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 1;
        chartsContainer.add(g1, gbc);

        // 2. Gráfico Torta 2: Citas por Especialidad Médica
        JPanel g2 = envolverGrafico(crearGraficoTorta(
                "2. Distribución de Citas por Especialidad Médica",
                dashboardService.obtenerCitasPorEspecialidad()));
        gbc.gridx = 1; gbc.gridy = 0; gbc.gridwidth = 1;
        chartsContainer.add(g2, gbc);

        // 3. Gráfico Barras / Histograma: Pacientes por Rangos de Edad
        JPanel g3 = envolverGrafico(crearGraficoBarras(
                "3. Distribución de Pacientes por Rangos de Edad (Histograma)",
                "Rango de Edad", "Cantidad de Pacientes",
                dashboardService.obtenerDistribucionRangosEdad(),
                PlotOrientation.VERTICAL, new Color(46, 134, 193)));
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        chartsContainer.add(g3, gbc);

        // 4. Estadística Libre N.º 1: Médicos más consultados (Barras Horizontales)
        JPanel g4 = envolverGrafico(crearGraficoBarras(
                "4. Médicos con Mayor Cantidad de Citas (Top 6)",
                "Médico", "Total de Citas",
                dashboardService.obtenerMedicosMasConsultados(6),
                PlotOrientation.HORIZONTAL, new Color(20, 145, 155)));
        gbc.gridx = 1; gbc.gridy = 1; gbc.gridwidth = 1;
        chartsContainer.add(g4, gbc);

        // 5. Estadística Libre N.º 2: Atenciones / Citas por Mes (Gráfico de Líneas + Puntos)
        int anioActual = Year.now().getValue();
        JPanel g5 = envolverGrafico(crearGraficoLineas(
                "5. Evolución Mensual de Atenciones y Citas Médicas (" + anioActual + ")",
                "Mes (YYYY-MM)", "Número de Citas",
                dashboardService.obtenerAtencionesPorMes(anioActual)));
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        chartsContainer.add(g5, gbc);
    }

    private JFreeChart crearGraficoTorta(String titulo, Map<String, Integer> datos) {
        DefaultPieDataset<String> ds = new DefaultPieDataset<>();
        datos.forEach(ds::setValue);

        JFreeChart chart = ChartFactory.createPieChart(titulo, ds, true, true, false);
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(UITheme.FONT_SUBTITLE);
        chart.getTitle().setPaint(UITheme.PRIMARY);

        @SuppressWarnings("unchecked")
        PiePlot<String> plot = (PiePlot<String>) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setShadowPaint(null);
        plot.setLabelFont(UITheme.FONT_SMALL);
        plot.setLabelBackgroundPaint(new Color(248, 250, 252));
        plot.setLabelGenerator(new StandardPieSectionLabelGenerator(
                "{0}: {1} ({2})", new DecimalFormat("0"), new DecimalFormat("0.0%")));

        int i = 0;
        for (String key : datos.keySet()) {
            plot.setSectionPaint(key, PALETA[i % PALETA.length]);
            i++;
        }
        return chart;
    }

    private JFreeChart crearGraficoBarras(String titulo, String ejeX, String ejeY,
                                          Map<String, Integer> datos, PlotOrientation orientacion, Color baseColor) {
        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        datos.forEach((k, v) -> ds.addValue(v, ejeY, k));

        JFreeChart chart = ChartFactory.createBarChart(
                titulo, ejeX, ejeY, ds, orientacion, true, true, false);
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(UITheme.FONT_SUBTITLE);
        chart.getTitle().setPaint(UITheme.PRIMARY);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(new Color(250, 252, 254));
        plot.setRangeGridlinePaint(UITheme.BORDER_COLOR);
        plot.setOutlineVisible(false);

        BarRenderer renderer = new BarRenderer() {
            @Override
            public Paint getItemPaint(int row, int col) {
                return PALETA[col % PALETA.length];
            }
        };
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setShadowVisible(false);
        renderer.setDefaultItemLabelsVisible(true);
        renderer.setDefaultItemLabelFont(UITheme.FONT_BOLD);
        renderer.setDefaultItemLabelGenerator(new StandardCategoryItemLabelGenerator());
        renderer.setSeriesPaint(0, baseColor);
        plot.setRenderer(renderer);

        return chart;
    }

    private JFreeChart crearGraficoLineas(String titulo, String ejeX, String ejeY, Map<String, Integer> datos) {
        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        datos.forEach((k, v) -> ds.addValue(v, "Citas Registradas", k));

        JFreeChart chart = ChartFactory.createLineChart(
                titulo, ejeX, ejeY, ds, PlotOrientation.VERTICAL, true, true, false);
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(UITheme.FONT_SUBTITLE);
        chart.getTitle().setPaint(UITheme.PRIMARY);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(new Color(250, 252, 254));
        plot.setRangeGridlinePaint(UITheme.BORDER_COLOR);
        plot.setOutlineVisible(false);

        LineAndShapeRenderer renderer = new LineAndShapeRenderer(true, true);
        renderer.setSeriesPaint(0, UITheme.ACCENT);
        renderer.setSeriesStroke(0, new BasicStroke(3.0f));
        renderer.setDefaultItemLabelsVisible(true);
        renderer.setDefaultItemLabelFont(UITheme.FONT_BOLD);
        renderer.setDefaultItemLabelGenerator(new StandardCategoryItemLabelGenerator());
        plot.setRenderer(renderer);

        return chart;
    }

    private JPanel envolverGrafico(JFreeChart chart) {
        ChartPanel cp = new ChartPanel(chart);
        cp.setPreferredSize(new Dimension(520, 310));
        cp.setMouseWheelEnabled(true);
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_COLOR, 1, true),
                new EmptyBorder(6, 6, 6, 6)));
        card.add(cp, BorderLayout.CENTER);
        return card;
    }
}
