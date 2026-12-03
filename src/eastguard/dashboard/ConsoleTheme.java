package eastguard.dashboard;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicSplitPaneDivider;
import javax.swing.plaf.basic.BasicSplitPaneUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;

/**
 * Minimalistic dark theme tokens and pure-JDK Swing styling helpers for the EastGuard operator console.
 * Uses a restrained 5-color core palette with flat surfaces, 1px hairline borders, and zero animations.
 */
public final class ConsoleTheme {
    // Core 5-color palette
    public static final Color BG = new Color(0x0F141A);
    public static final Color SURFACE = new Color(0x171F2A);
    public static final Color BORDER = new Color(0x2A3544);
    public static final Color TEXT = new Color(0xE6EDF3);
    public static final Color ACCENT = new Color(0x4C8BF5);

    // Muted text and subtle table selection derived directly from the dark slate ramp
    public static final Color TEXT_MUTED = new Color(0x94A3B8);
    public static final Color ROW_HIGHLIGHT = new Color(0x1D2736);
    public static final Color SELECTION = new Color(0x223247);

    // Minimal semantic tones (used strictly for status indicators and topology links)
    public static final Color STATUS_OK = new Color(0x4CAF7D);
    public static final Color STATUS_WARN = new Color(0xD99B38);
    public static final Color STATUS_ALERT = new Color(0xE06C75);

    // Typography
    public static final Font FONT_BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font(Font.SANS_SERIF, Font.BOLD, 13);
    public static final Font FONT_TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 14);
    public static final Font FONT_SMALL = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
    public static final Font FONT_MONO = new Font(Font.MONOSPACED, Font.PLAIN, 12);

    private ConsoleTheme() {
    }

    /** Installs dark UI defaults across standard Swing components and option dialogs. */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to active LAF defaults if cross-platform LAF cannot be loaded.
        }
        UIManager.put("control", SURFACE);
        UIManager.put("controlShadow", BORDER);
        UIManager.put("controlDkShadow", TEXT_MUTED);
        UIManager.put("controlHighlight", BORDER);
        UIManager.put("controlLtHighlight", SURFACE);
        UIManager.put("text", TEXT);
        UIManager.put("info", SURFACE);
        UIManager.put("infoText", TEXT);

        UIManager.put("Panel.background", BG);
        UIManager.put("Panel.foreground", TEXT);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Label.font", FONT_BODY);

        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("OptionPane.foreground", TEXT);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("OptionPane.buttonFont", FONT_BODY);

        UIManager.put("Button.background", SURFACE);
        UIManager.put("Button.foreground", TEXT);
        UIManager.put("Button.select", BORDER);
        UIManager.put("Button.disabledText", TEXT_MUTED);
        UIManager.put("Button.font", FONT_BODY);
        UIManager.put("Button.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));

        UIManager.put("CheckBox.background", SURFACE);
        UIManager.put("CheckBox.foreground", TEXT);
        UIManager.put("CheckBox.font", FONT_BODY);

        UIManager.put("TextField.background", BG);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.caretForeground", TEXT);
        UIManager.put("TextField.selectionBackground", SELECTION);
        UIManager.put("TextField.selectionForeground", TEXT);
        UIManager.put("TextField.inactiveForeground", TEXT_MUTED);
        UIManager.put("TextField.font", FONT_BODY);

        UIManager.put("FormattedTextField.background", BG);
        UIManager.put("FormattedTextField.foreground", TEXT);
        UIManager.put("FormattedTextField.caretForeground", TEXT);
        UIManager.put("FormattedTextField.selectionBackground", SELECTION);
        UIManager.put("FormattedTextField.selectionForeground", TEXT);
        UIManager.put("FormattedTextField.font", FONT_BODY);

        UIManager.put("TextArea.background", BG);
        UIManager.put("TextArea.foreground", TEXT);
        UIManager.put("TextArea.caretForeground", TEXT);
        UIManager.put("TextArea.selectionBackground", SELECTION);
        UIManager.put("TextArea.selectionForeground", TEXT);
        UIManager.put("TextArea.font", FONT_MONO);

        UIManager.put("ComboBox.background", BG);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("ComboBox.selectionBackground", SELECTION);
        UIManager.put("ComboBox.selectionForeground", TEXT);
        UIManager.put("ComboBox.buttonBackground", SURFACE);
        UIManager.put("ComboBox.buttonShadow", BORDER);
        UIManager.put("ComboBox.buttonDarkShadow", BORDER);
        UIManager.put("ComboBox.buttonHighlight", BORDER);
        UIManager.put("ComboBox.font", FONT_BODY);

        UIManager.put("List.background", SURFACE);
        UIManager.put("List.foreground", TEXT);
        UIManager.put("List.selectionBackground", SELECTION);
        UIManager.put("List.selectionForeground", TEXT);
        UIManager.put("PopupMenu.background", SURFACE);
        UIManager.put("PopupMenu.border", BorderFactory.createLineBorder(BORDER, 1));

        UIManager.put("Spinner.background", BG);
        UIManager.put("Spinner.foreground", TEXT);
        UIManager.put("Spinner.font", FONT_BODY);

        UIManager.put("Table.background", BG);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("Table.selectionBackground", SELECTION);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("Table.font", FONT_BODY);

        UIManager.put("TableHeader.background", SURFACE);
        UIManager.put("TableHeader.foreground", TEXT_MUTED);
        UIManager.put("TableHeader.font", FONT_BOLD);
        UIManager.put("TableHeader.cellBorder", BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        UIManager.put("ScrollPane.background", BG);
        UIManager.put("Viewport.background", BG);
        UIManager.put("SplitPane.background", BG);

        UIManager.put("TabbedPane.background", SURFACE);
        UIManager.put("TabbedPane.foreground", TEXT);
        UIManager.put("TabbedPane.selected", BG);
        UIManager.put("TabbedPane.contentAreaColor", BG);
        UIManager.put("TabbedPane.font", FONT_BODY);

        UIManager.put("ToolTip.background", SURFACE);
        UIManager.put("ToolTip.foreground", TEXT);
        UIManager.put("ToolTip.font", FONT_SMALL);
        UIManager.put("ToolTip.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
    }

    static Border cardBorder(int padding) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(padding, padding, padding, padding));
    }

    static JPanel surfacePanel(java.awt.LayoutManager layout, int padding) {
        JPanel p = new JPanel(layout);
        p.setBackground(SURFACE);
        p.setBorder(cardBorder(padding));
        return p;
    }

    static void styleTabbedPane(JTabbedPane tabs) {
        tabs.setOpaque(true);
        tabs.setBackground(SURFACE);
        tabs.setForeground(TEXT);
        tabs.setFont(FONT_BODY);
        tabs.setBorder(BorderFactory.createEmptyBorder());
        tabs.setUI(new FlatTabbedPaneUI());
    }

    static void styleScrollPane(JScrollPane sp) {
        sp.setBackground(BG);
        sp.getViewport().setBackground(BG);
        sp.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        sp.getVerticalScrollBar().setUI(new FlatScrollBarUI());
        sp.getHorizontalScrollBar().setUI(new FlatScrollBarUI());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getHorizontalScrollBar().setUnitIncrement(16);
        if (sp.getViewport().getView() instanceof JTable table) {
            sp.setColumnHeaderView(table.getTableHeader());
            if (sp.getColumnHeader() != null) {
                sp.getColumnHeader().setBackground(SURFACE);
            }
            JPanel corner = new JPanel();
            corner.setBackground(SURFACE);
            corner.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
            sp.setCorner(JScrollPane.UPPER_RIGHT_CORNER, corner);
        }
    }

    static void styleSplitPane(JSplitPane split) {
        split.setBackground(BG);
        split.setBorder(BorderFactory.createEmptyBorder());
        split.setDividerSize(7);
        split.setContinuousLayout(true);
        split.setUI(new BasicSplitPaneUI() {
            @Override
            public BasicSplitPaneDivider createDefaultDivider() {
                return new BasicSplitPaneDivider(this) {
                    private static final long serialVersionUID = 1L;

                    @Override
                    public void paint(Graphics g) {
                        g.setColor(BG);
                        g.fillRect(0, 0, getWidth(), getHeight());
                        g.setColor(BORDER);
                        if (getOrientation() == JSplitPane.HORIZONTAL_SPLIT) {
                            int x = getWidth() / 2;
                            g.drawLine(x, 0, x, getHeight());
                        } else {
                            int y = getHeight() / 2;
                            g.drawLine(0, y, getWidth(), y);
                        }
                    }
                };
            }
        });
    }

    static void styleButton(JButton button, boolean primary) {
        button.setUI(new FlatButtonUI(primary));
        button.setFont(primary ? FONT_BOLD : FONT_BODY);
        button.setFocusPainted(false);
        button.setRolloverEnabled(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? ACCENT : BORDER, 1),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        updateButtonColors(button, primary);
        button.addPropertyChangeListener("enabled", evt -> updateButtonColors(button, primary));
    }

    private static void updateButtonColors(JButton button, boolean primary) {
        boolean on = button.isEnabled();
        if (primary) {
            button.setBackground(on ? ACCENT : SURFACE);
            button.setForeground(on ? BG : TEXT_MUTED);
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(on ? ACCENT : BORDER, 1),
                    BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        } else {
            button.setBackground(SURFACE);
            button.setForeground(on ? TEXT : TEXT_MUTED);
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER, 1),
                    BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        }
    }

    static void styleInput(JTextComponent field) {
        field.setBackground(BG);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setSelectionColor(SELECTION);
        field.setSelectedTextColor(TEXT);
        field.setFont(FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
    }

    static void styleTextArea(JTextComponent area) {
        area.setBackground(BG);
        area.setForeground(TEXT);
        area.setCaretColor(TEXT);
        area.setSelectionColor(SELECTION);
        area.setSelectedTextColor(TEXT);
        area.setFont(FONT_MONO);
        area.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
    }

    static <T> void styleComboBox(JComboBox<T> box) {
        box.setBackground(BG);
        box.setForeground(TEXT);
        box.setFont(FONT_BODY);
        box.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        box.setUI(new FlatComboBoxUI());
        box.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setBackground(isSelected ? SELECTION : (index < 0 ? BG : SURFACE));
                label.setForeground(TEXT);
                label.setFont(FONT_BODY);
                label.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
                return label;
            }
        });
    }

    static void styleSpinner(JSpinner spinner) {
        spinner.setUI(new FlatSpinnerUI());
        spinner.setBackground(BG);
        spinner.setForeground(TEXT);
        spinner.setFont(FONT_BODY);
        spinner.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor def) {
            def.setBackground(BG);
            def.getTextField().setBackground(BG);
            def.getTextField().setForeground(TEXT);
            def.getTextField().setCaretColor(TEXT);
            def.getTextField().setFont(FONT_BODY);
            def.getTextField().setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        }
    }

    static void styleTable(JTable table) {
        table.setBackground(BG);
        table.setForeground(TEXT);
        table.setFont(FONT_BODY);
        table.setRowHeight(30);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setReorderingAllowed(false);
            header.setOpaque(true);
            header.setBackground(SURFACE);
            header.setForeground(TEXT_MUTED);
            header.setFont(FONT_BOLD);
            header.setDefaultRenderer(new DefaultTableCellRenderer() {
                private static final long serialVersionUID = 1L;

                @Override
                public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                        boolean hasFocus, int row, int column) {
                    JLabel l = (JLabel) super.getTableCellRendererComponent(t, value, false, false, row, column);
                    l.setHorizontalAlignment(SwingConstants.LEFT);
                    l.setBackground(SURFACE);
                    l.setForeground(TEXT_MUTED);
                    l.setFont(FONT_BOLD);
                    l.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                            BorderFactory.createEmptyBorder(8, 10, 8, 10)));
                    return l;
                }
            });
        }

        table.setDefaultRenderer(Object.class, new DefaultCellRenderer(false));
        table.setDefaultRenderer(Boolean.class, new DarkBooleanRenderer());
        JCheckBox checkEditor = new JCheckBox();
        checkEditor.setHorizontalAlignment(SwingConstants.CENTER);
        checkEditor.setBackground(SELECTION);
        checkEditor.setForeground(TEXT);
        table.setDefaultEditor(Boolean.class, new javax.swing.DefaultCellEditor(checkEditor));
    }

    static DefaultTableCellRenderer paddedCellRenderer(boolean monospace) {
        return new DefaultCellRenderer(monospace);
    }

    private static class DefaultCellRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        private final boolean monospace;

        DefaultCellRenderer(boolean monospace) {
            this.monospace = monospace;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setFont(monospace ? FONT_MONO : FONT_BODY);
            setForeground(TEXT);
            if (!isSelected) {
                setBackground(row % 2 == 0 ? BG : SURFACE);
            }
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            return this;
        }
    }

    private static final class DarkBooleanRenderer extends JCheckBox implements javax.swing.table.TableCellRenderer {
        private static final long serialVersionUID = 1L;

        DarkBooleanRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            setSelected(Boolean.TRUE.equals(value));
            setEnabled(table.isCellEditable(row, column));
            setBackground(isSelected ? SELECTION : (row % 2 == 0 ? BG : SURFACE));
            setForeground(TEXT);
            return this;
        }
    }

    private static final class FlatButtonUI extends BasicButtonUI {
        private final boolean primary;

        FlatButtonUI(boolean primary) {
            this.primary = primary;
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            JButton b = (JButton) c;
            g.setColor(b.getBackground());
            g.fillRect(0, 0, b.getWidth(), b.getHeight());
            super.paint(g, c);
        }

        @Override
        protected void paintButtonPressed(Graphics g, javax.swing.AbstractButton b) {
            g.setColor(primary ? ACCENT.darker() : BORDER);
            g.fillRect(0, 0, b.getWidth(), b.getHeight());
        }

        @Override
        protected void paintText(Graphics g, javax.swing.AbstractButton b, Rectangle textRect, String text) {
            if (g instanceof Graphics2D g2) {
                g2.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            }
            g.setFont(b.getFont());
            g.setColor(b.isEnabled() ? b.getForeground() : TEXT_MUTED);
            java.awt.FontMetrics fm = g.getFontMetrics();
            g.drawString(text, textRect.x, textRect.y + fm.getAscent());
        }
    }

    private static final class FlatComboBoxUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton("v");
            b.setUI(new FlatButtonUI(false));
            b.setFont(FONT_SMALL);
            b.setBackground(SURFACE);
            b.setForeground(TEXT_MUTED);
            b.setFocusPainted(false);
            b.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 1, 0, 0, BORDER),
                    BorderFactory.createEmptyBorder(0, 8, 0, 8)));
            return b;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            g.setColor(BG);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }
    }

    private static final class FlatSpinnerUI extends javax.swing.plaf.basic.BasicSpinnerUI {
        @Override
        protected Component createNextButton() {
            JButton b = spinnerButton("+", false);
            installNextButtonListeners(b);
            return b;
        }

        @Override
        protected Component createPreviousButton() {
            JButton b = spinnerButton("-", true);
            installPreviousButtonListeners(b);
            return b;
        }

        private static JButton spinnerButton(String label, boolean topHairline) {
            JButton b = new JButton(label);
            b.setUI(new FlatButtonUI(false));
            b.setFont(FONT_SMALL);
            b.setBackground(SURFACE);
            b.setForeground(TEXT_MUTED);
            b.setFocusPainted(false);
            b.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(topHairline ? 1 : 0, 1, 0, 0, BORDER),
                    BorderFactory.createEmptyBorder(0, 6, 0, 6)));
            return b;
        }
    }

    private static final class FlatTabbedPaneUI extends BasicTabbedPaneUI {
        @Override
        protected void installDefaults() {
            super.installDefaults();
            tabAreaInsets = new Insets(4, 12, 0, 12);
            tabInsets = new Insets(9, 16, 9, 16);
            selectedTabPadInsets = new Insets(0, 0, 0, 0);
            contentBorderInsets = new Insets(1, 0, 0, 0);
        }

        @Override
        protected void paintTabArea(Graphics g, int tabPlacement, int selectedIndex) {
            g.setColor(SURFACE);
            g.fillRect(0, 0, tabPane.getWidth(), calculateTabAreaHeight(tabPlacement, runCount, maxTabHeight));
            super.paintTabArea(g, tabPlacement, selectedIndex);
        }

        @Override
        protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h,
                boolean isSelected) {
            g.setColor(isSelected ? BG : SURFACE);
            g.fillRect(x, y, w, h);
        }

        @Override
        protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h,
                boolean isSelected) {
            if (isSelected) {
                g.setColor(ACCENT);
                g.fillRect(x, y + h - 2, w, 2);
            }
        }

        @Override
        protected void paintText(Graphics g, int tabPlacement, Font font, java.awt.FontMetrics metrics, int tabIndex,
                String title, Rectangle textRect, boolean isSelected) {
            if (g instanceof Graphics2D g2) {
                g2.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            }
            g.setFont(isSelected ? FONT_BOLD : FONT_BODY);
            g.setColor(isSelected ? TEXT : TEXT_MUTED);
            g.drawString(title, textRect.x, textRect.y + metrics.getAscent());
        }

        @Override
        protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects, int tabIndex,
                Rectangle iconRect, Rectangle textRect, boolean isSelected) {
            // Flat aesthetic without dotted focus boxes inside tabs.
        }

        @Override
        protected void paintContentBorderTopEdge(Graphics g, int tabPlacement, int selectedIndex, int x, int y, int w,
                int h) {
            g.setColor(BORDER);
            g.fillRect(x, y, w, 1);
        }

        @Override
        protected void paintContentBorderLeftEdge(Graphics g, int tabPlacement, int selectedIndex, int x, int y, int w,
                int h) {
        }

        @Override
        protected void paintContentBorderRightEdge(Graphics g, int tabPlacement, int selectedIndex, int x, int y,
                int w, int h) {
        }

        @Override
        protected void paintContentBorderBottomEdge(Graphics g, int tabPlacement, int selectedIndex, int x, int y,
                int w, int h) {
        }
    }

    private static final class FlatScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            trackColor = BG;
            thumbColor = BORDER;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return zeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return zeroButton();
        }

        private static JButton zeroButton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            g.setColor(BG);
            g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setColor(isThumbRollover() ? TEXT_MUTED : BORDER);
                g2.fillRect(thumbBounds.x + 2, thumbBounds.y + 2,
                        Math.max(2, thumbBounds.width - 4), Math.max(2, thumbBounds.height - 4));
            } finally {
                g2.dispose();
            }
        }
    }
}
