package eastguard.dashboard;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Alert view (spec §7.3): signal, score, trusted identity or IP, action outcome and time. The Stage column says
 * in words whether the control plane <b>committed</b> the action or <b>refused</b> the detector's proposal; a
 * committed row is also bold, so colour is not the only cue.
 */
public final class AlertTable extends JPanel {
    private static final long serialVersionUID = 1L;
    private final transient ConsoleModel model;
    private final RowTableModel<AlertRows.Row> rows = new RowTableModel<>(new String[] {"Time (UTC)", "Stage", "Action",
            "Trusted identity / IP", "Score", "Signals", "Outcome"}, (r, c) -> switch (c) {
                case 0 -> r.time();
                case 1 -> r.stage();
                case 2 -> r.action();
                case 3 -> r.target();
                case 4 -> r.score();
                case 5 -> r.signals();
                default -> r.outcome();
            });
    private final JLabel note = new JLabel();

    public AlertTable(ConsoleModel model) {
        super(new BorderLayout(0, 10));
        this.model = model;
        setBackground(ConsoleTheme.BG);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JTable table = new JTable(rows);
        table.setAutoCreateRowSorter(true);
        ConsoleTheme.styleTable(table);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, focus, row, col);
                AlertRows.Row r = rows.row(t.convertRowIndexToModel(row));
                boolean committed = r != null && AlertRows.COMMITTED.equals(r.stage());
                Font base = (col == 0 || col == 4) ? ConsoleTheme.FONT_MONO : ConsoleTheme.FONT_BODY;
                c.setFont(base.deriveFont(committed ? Font.BOLD : Font.PLAIN));
                c.setForeground(col == 1 && committed ? ConsoleTheme.STATUS_WARN : ConsoleTheme.TEXT);
                if (!sel) {
                    c.setBackground(committed ? ConsoleTheme.ROW_HIGHLIGHT
                            : (row % 2 == 0 ? ConsoleTheme.BG : ConsoleTheme.SURFACE));
                }
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return c;
            }
        });
        table.getColumnModel().getColumn(0).setPreferredWidth(205);
        table.getColumnModel().getColumn(1).setPreferredWidth(165);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(175);
        table.getColumnModel().getColumn(4).setPreferredWidth(65);
        table.getColumnModel().getColumn(5).setPreferredWidth(180);
        table.getColumnModel().getColumn(6).setPreferredWidth(300);

        note.setText("Committed: the control plane journaled the action. Proposed (refused): the detector asked and the"
                + " control plane said no (alert-only, ineligible, conflicting or over the limit).");
        note.setOpaque(true);
        note.setBackground(ConsoleTheme.SURFACE);
        note.setForeground(ConsoleTheme.TEXT_MUTED);
        note.setFont(ConsoleTheme.FONT_SMALL);
        note.setBorder(ConsoleTheme.cardBorder(10));

        JScrollPane scroll = new JScrollPane(table);
        ConsoleTheme.styleScrollPane(scroll);
        add(note, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        model.onChange(this::refresh);
        refresh();
    }

    private void refresh() {
        ConsoleSnapshot d = model.data();
        rows.setRows(d == null ? java.util.List.of() : AlertRows.of(d.dashboard()));
    }
}
