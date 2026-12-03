package eastguard.dashboard;

import eastguard.common.Selector;
import eastguard.common.SelectorType;
import eastguard.control.Dto;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;

/**
 * Quarantine panel (spec §7.3): active restrictions with selector type, reason, expiry and overlapping
 * restrictions (others committed by the same action); a form to quarantine one typed selector and a release of
 * the selected one. Both need a reason and a confirmation. For a quarantined identity it lists the services the
 * <em>policy</em> allows it to reach, labeled as its potential blast radius, never as observed compromise.
 */
public final class QuarantinePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final transient ConsoleModel model;
    private final transient DashboardController controller;
    private final RowTableModel<Dto.RestrictionView> rows;
    private final JTable table;
    private final JComboBox<SelectorType> type = new JComboBox<>(SelectorType.values());
    private final JTextField value = new JTextField(16);
    private final JSpinner ttlMinutes = new JSpinner(new SpinnerNumberModel(5, 1, 24 * 60, 1));
    private final JTextField reason = new JTextField(28);
    private final JButton quarantine = new JButton("Quarantine...");
    private final JButton release = new JButton("Release selected...");
    private final JLabel why = new JLabel();
    private final JTextArea blast = new JTextArea(4, 60);
    private transient List<Dto.RestrictionView> current = List.of();

    public QuarantinePanel(ConsoleModel model, DashboardController controller) {
        super(new BorderLayout(0, 10));
        this.model = model;
        this.controller = controller;
        setBackground(ConsoleTheme.BG);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        rows = new RowTableModel<>(new String[] {"Selector type", "Selector", "Reason", "Actor", "Started (UTC)",
                "Expires (UTC)", "Revision", "Overlapping restrictions"}, (r, c) -> switch (c) {
                    case 0 -> r.selector().type().name();
                    case 1 -> r.selector().type() == SelectorType.IDENTITY ? r.selector().identity() : r.selector().ip().toString();
                    case 2 -> r.reason();
                    case 3 -> r.actor();
                    case 4 -> Instant.ofEpochMilli(r.startMillis()).toString();
                    case 5 -> Instant.ofEpochMilli(r.expiryMillis()).toString();
                    case 6 -> r.revision();
                    default -> overlaps(r);
                });
        table = new JTable(rows);
        ConsoleTheme.styleTable(table);
        var mono = ConsoleTheme.paddedCellRenderer(true);
        table.getColumnModel().getColumn(4).setCellRenderer(mono);
        table.getColumnModel().getColumn(5).setCellRenderer(mono);
        table.getColumnModel().getColumn(6).setCellRenderer(mono);
        table.getColumnModel().getColumn(0).setPreferredWidth(120);
        table.getColumnModel().getColumn(1).setPreferredWidth(125);
        table.getColumnModel().getColumn(2).setPreferredWidth(135);
        table.getColumnModel().getColumn(3).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setPreferredWidth(205);
        table.getColumnModel().getColumn(5).setPreferredWidth(205);
        table.getColumnModel().getColumn(6).setPreferredWidth(80);
        table.getColumnModel().getColumn(7).setPreferredWidth(205);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> showBlastRadius());

        JScrollPane tableScroll = new JScrollPane(table);
        ConsoleTheme.styleScrollPane(tableScroll);
        add(tableScroll, BorderLayout.CENTER);

        ConsoleTheme.styleComboBox(type);
        ConsoleTheme.styleInput(value);
        ConsoleTheme.styleSpinner(ttlMinutes);
        ConsoleTheme.styleInput(reason);
        ConsoleTheme.styleButton(quarantine, true);
        ConsoleTheme.styleButton(release, false);
        why.setFont(ConsoleTheme.FONT_SMALL);
        why.setForeground(ConsoleTheme.TEXT_MUTED);

        JPanel form = ConsoleTheme.surfacePanel(new GridBagLayout(), 10);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(4, 0, 4, 10);

        gbc.gridy = 0;
        gbc.gridx = 0;
        form.add(mutedLabel("Selector type"), gbc);
        gbc.gridx = 1;
        form.add(type, gbc);
        gbc.gridx = 2;
        form.add(mutedLabel("identity or IP"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(value, gbc);
        gbc.gridx = 4;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        form.add(mutedLabel("TTL (minutes)"), gbc);
        gbc.gridx = 5;
        gbc.insets = new Insets(4, 0, 4, 0);
        form.add(ttlMinutes, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(4, 0, 4, 10);
        gbc.gridx = 0;
        form.add(mutedLabel("Reason (required)"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(reason, gbc);
        gbc.gridwidth = 1;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.gridx = 4;
        form.add(quarantine, gbc);
        gbc.gridx = 5;
        gbc.insets = new Insets(4, 0, 4, 0);
        form.add(release, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 6;
        gbc.insets = new Insets(2, 0, 0, 0);
        form.add(why, gbc);

        blast.setEditable(false);
        blast.setLineWrap(true);
        blast.setWrapStyleWord(true);
        ConsoleTheme.styleTextArea(blast);
        blast.setFont(ConsoleTheme.FONT_BODY);
        blast.setBackground(ConsoleTheme.SURFACE);

        JScrollPane blastScroll = new JScrollPane(blast);
        ConsoleTheme.styleScrollPane(blastScroll);

        JPanel south = new JPanel(new BorderLayout(0, 10));
        south.setBackground(ConsoleTheme.BG);
        south.add(form, BorderLayout.NORTH);
        south.add(blastScroll, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        quarantine.addActionListener(e -> confirmQuarantine());
        release.addActionListener(e -> confirmRelease());
        model.onChange(this::refresh);
        refresh();
    }

    private static JLabel mutedLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(ConsoleTheme.FONT_SMALL);
        l.setForeground(ConsoleTheme.TEXT_MUTED);
        return l;
    }

    private String overlaps(Dto.RestrictionView r) {
        return current.stream().filter(o -> o != r && o.revision() == r.revision()).map(o -> o.selector().toString())
                .collect(Collectors.joining(", "));
    }

    private void confirmQuarantine() {
        Selector s;
        try {
            s = DashboardController.selector((SelectorType) type.getSelectedItem(), value.getText());
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Quarantine", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String bad = DashboardController.checkReason(reason.getText());
        if (bad != null) {
            JOptionPane.showMessageDialog(this, bad, "Quarantine", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Duration ttl = Duration.ofMinutes(((Number) ttlMinutes.getValue()).longValue());
        if (JOptionPane.showConfirmDialog(this, "Quarantine " + s + " for " + ttl.toMinutes() + " min?\nReason: "
                + reason.getText() + "\nEvery gateway closes its matching sessions.", "Confirm quarantine",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.OK_OPTION) {
            controller.quarantine(s, ttl, reason.getText());
        }
    }

    private void confirmRelease() {
        Dto.RestrictionView r = rows.row(table.getSelectedRow());
        if (r == null) {
            JOptionPane.showMessageDialog(this, "Select a restriction first.", "Release", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String bad = DashboardController.checkReason(reason.getText());
        if (bad != null) {
            JOptionPane.showMessageDialog(this, bad, "Release", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String extra = overlaps(r).isEmpty() ? "" : "\nStill active after this release: " + overlaps(r);
        if (JOptionPane.showConfirmDialog(this, "Release " + r.selector() + "?\nReason: " + reason.getText()
                + "\nLeases issued before the release stay invalid; the workload needs a fresh lease." + extra,
                "Confirm release", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.OK_OPTION) {
            controller.release(r.selector(), reason.getText());
        }
    }

    private void showBlastRadius() {
        ConsoleSnapshot d = model.data();
        Dto.RestrictionView r = rows.row(table.getSelectedRow());
        if (d == null || r == null) {
            blast.setForeground(ConsoleTheme.TEXT_MUTED);
            blast.setText("Select a quarantined identity to see its " + TopologyModel.BLAST_RADIUS_LABEL + ".");
            return;
        }
        if (r.selector().type() != SelectorType.IDENTITY) {
            blast.setForeground(ConsoleTheme.TEXT_MUTED);
            blast.setText(r.selector() + " is an IP selector: the policy is written per identity, so no policy-allowed"
                    + " destinations can be derived for it.");
            return;
        }
        List<String> services = TopologyModel.blastRadius(r.selector().identity(), d.draft().approved());
        blast.setForeground(ConsoleTheme.TEXT);
        blast.setText("[!] " + r.selector().identity() + ": " + TopologyModel.BLAST_RADIUS_LABEL + ":\n  "
                + (services.isEmpty() ? "(no approved destinations)" : String.join(", ", services))
                + "\nThese are destinations the policy allows. They are not evidence of compromise.");
    }

    private void refresh() {
        ConsoleSnapshot d = model.data();
        current = d == null ? List.of() : d.dashboard().restrictions();
        int selected = table.getSelectedRow();
        rows.setRows(current);
        if (selected >= 0 && selected < current.size()) {
            table.setRowSelectionInterval(selected, selected);
        }
        boolean ok = model.canOperate();
        quarantine.setEnabled(ok);
        release.setEnabled(ok);
        String w = model.whyNotOperate();
        why.setText(w == null ? model.lastAction() : "(" + w + ")");
        quarantine.setToolTipText(w);
        release.setToolTipText(w);
        showBlastRadius();
    }
}
