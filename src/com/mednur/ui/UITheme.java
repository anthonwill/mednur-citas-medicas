package com.mednur.ui;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * UITheme — Paleta oficial del Frontend de Clínica MEDNUR Equipetrol:
 *   - Azul Marino (#0F2942): color principal, barras y headers (texto #FFFFFF)
 *   - Verde Menta (#3EB489 / #A8E6CF): acciones positivas, guardar/confirmar y acentos
 *   - Amarillo Oro (#FFD700 / #E5B80B): botones de diagramas, consultas especiales, destacados y bordes
 *
 * Nota: Los colores de los gráficos JFreeChart en DashboardPanel se mantienen intactos.
 */
public class UITheme {

    // ── Paleta Oficial Frontend MEDNUR ─────────────────────────────
    public static final Color PRIMARY       = new Color(15, 41, 66);    // #0F2942 Azul Marino
    public static final Color PRIMARY_LIGHT = new Color(25, 62, 98);    // Azul Marino medio
    public static final Color MINT          = new Color(62, 180, 137);  // #3EB489 Verde Menta
    public static final Color MINT_LIGHT    = new Color(168, 230, 207); // #A8E6CF Verde Menta claro
    public static final Color GOLD          = new Color(229, 184, 11);  // #E5B80B Amarillo Oro
    public static final Color GOLD_BRIGHT   = new Color(255, 215, 0);   // #FFD700 Amarillo Oro brillante

    // Aliases semánticos usados por todos los paneles
    public static final Color ACCENT        = MINT;
    public static final Color SUCCESS       = MINT;
    public static final Color WARNING       = GOLD;
    public static final Color DANGER        = new Color(192, 57, 43);
    public static final Color BG_LIGHT      = new Color(244, 248, 250);
    public static final Color CARD_BG       = Color.WHITE;
    public static final Color BORDER_COLOR  = new Color(210, 222, 232);
    public static final Color TEXT_DARK     = PRIMARY;
    public static final Color TEXT_MUTED    = new Color(90, 108, 126);

    public static final Font FONT_TITLE    = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_REGULAR  = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD     = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL    = new Font("Segoe UI", Font.PLAIN, 11);

    /**
     * Crea un botón con contraste automático:
     *   - Amarillo Oro / Verde Menta claro -> texto Azul Marino (#0F2942)
     *   - Azul Marino / Verde Menta / Rojo -> texto Blanco (#FFFFFF)
     */
    public static JButton crearBoton(String texto, Color bg) {
        JButton btn = new JButton(texto);
        btn.setFont(FONT_BOLD);
        btn.setBackground(bg);

        boolean fondoClaro = bg.equals(GOLD) || bg.equals(GOLD_BRIGHT) || bg.equals(MINT_LIGHT);
        btn.setForeground(fondoClaro ? PRIMARY : Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        if (bg.equals(GOLD) || bg.equals(GOLD_BRIGHT)) {
            btn.setBorderPainted(true);
            btn.setBorder(new CompoundBorder(
                    new LineBorder(new Color(180, 140, 5), 1, true),
                    new EmptyBorder(6, 14, 6, 14)));
        } else {
            btn.setBorderPainted(false);
            btn.setBorder(new EmptyBorder(7, 14, 7, 14));
        }
        return btn;
    }

    /**
     * Renderer personalizado para JTableHeader compatible con Windows Look & Feel.
     * Fuerza opacidad (setOpaque(true)), fondo Azul Marino (#0F2942), texto Blanco (#FFFFFF),
     * fuente negrita y borde inferior en Amarillo Oro (#E5B80B).
     */
    public static DefaultTableCellRenderer crearHeaderRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                lbl.setOpaque(true);
                lbl.setBackground(PRIMARY);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(FONT_BOLD);
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setBorder(new CompoundBorder(
                        new CompoundBorder(
                                new MatteBorder(0, 0, 2, 0, GOLD),
                                new MatteBorder(0, 0, 0, 1, PRIMARY_LIGHT)),
                        new EmptyBorder(6, 8, 6, 8)));
                return lbl;
            }
        };
    }

    /** Aplica (o reaplica) el estilo del JTableHeader, útil tras cambiar el DefaultTableModel o setDataVector(). */
    public static void aplicarHeaderEstilo(JTable tabla) {
        JTableHeader header = tabla.getTableHeader();
        if (header == null) return;
        DefaultTableCellRenderer headerRenderer = crearHeaderRenderer();
        header.setDefaultRenderer(headerRenderer);
        header.setOpaque(true);
        header.setBackground(PRIMARY);
        header.setForeground(Color.WHITE);
        header.setFont(FONT_BOLD);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 34));
        for (int i = 0; i < tabla.getColumnModel().getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }
        header.revalidate();
        header.repaint();
    }

    public static void estilizarTabla(JTable tabla) {
        tabla.setFont(FONT_REGULAR);
        tabla.setRowHeight(26);
        tabla.setGridColor(BORDER_COLOR);
        tabla.setSelectionBackground(MINT_LIGHT);
        tabla.setSelectionForeground(PRIMARY);
        tabla.setShowHorizontalLines(true);
        tabla.setShowVerticalLines(false);
        tabla.setAutoCreateRowSorter(true);

        aplicarHeaderEstilo(tabla);

        // Reaplicar automáticamente si cambia el TableModel o si se reconstruyen las columnas (setDataVector)
        tabla.addPropertyChangeListener("model", evt -> aplicarHeaderEstilo(tabla));
        tabla.getColumnModel().addColumnModelListener(new javax.swing.event.TableColumnModelListener() {
            @Override public void columnAdded(javax.swing.event.TableColumnModelEvent e) {
                if (e.getToIndex() >= 0 && e.getToIndex() < tabla.getColumnModel().getColumnCount()) {
                    tabla.getColumnModel().getColumn(e.getToIndex()).setHeaderRenderer(crearHeaderRenderer());
                }
            }
            @Override public void columnRemoved(javax.swing.event.TableColumnModelEvent e) {}
            @Override public void columnMoved(javax.swing.event.TableColumnModelEvent e) {}
            @Override public void columnMarginChanged(javax.swing.event.ChangeEvent e) {}
            @Override public void columnSelectionChanged(javax.swing.event.ListSelectionEvent e) {}
        });

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel,
                                                           boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                if (!sel) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(246, 251, 249));
                    c.setForeground(PRIMARY);
                }
                setBorder(new EmptyBorder(0, 6, 0, 6));
                return c;
            }
        };
        tabla.setDefaultRenderer(Object.class, renderer);
    }

    public static JPanel crearEncabezadoPanel(String titulo, String subtitulo) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG_LIGHT);
        p.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 2, 0, GOLD),
                new EmptyBorder(6, 12, 8, 12)));
        JLabel lblT = new JLabel(titulo);
        lblT.setFont(FONT_TITLE);
        lblT.setForeground(PRIMARY);
        JLabel lblS = new JLabel(subtitulo);
        lblS.setFont(FONT_SMALL);
        lblS.setForeground(TEXT_MUTED);
        p.add(lblT, BorderLayout.NORTH);
        p.add(lblS, BorderLayout.SOUTH);
        return p;
    }

    public static void mostrarError(Component parent, String mensaje, Exception ex) {
        String detalle = (ex != null && ex.getMessage() != null) ? "\nDetalle: " + ex.getMessage() : "";
        JOptionPane.showMessageDialog(parent, mensaje + detalle, "Error — MEDNUR", JOptionPane.ERROR_MESSAGE);
    }

    public static void mostrarInfo(Component parent, String mensaje) {
        JOptionPane.showMessageDialog(parent, mensaje, "Clínica MEDNUR", JOptionPane.INFORMATION_MESSAGE);
    }
}
