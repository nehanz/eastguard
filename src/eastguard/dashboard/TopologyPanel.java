package eastguard.dashboard;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.geom.Path2D;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JPanel;

/**
 * Topology view (spec §7.3): workloads on the left, services on the right, one line per approved edge,
 * candidate, denied flow and blast-radius edge. Each kind has a <b>line style, a symbol and a text label</b>
 * (shown in the legend and on the line), so colour is never the only cue. Quarantined nodes carry a text marker.
 * Paints only what {@link TopologyModel} derived from the model; stale data is overlaid with a STALE notice.
 */
public final class TopologyPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color APPROVED = ConsoleTheme.STATUS_OK;
    private static final Color CANDIDATE = ConsoleTheme.ACCENT;
    private static final Color DENIED = ConsoleTheme.STATUS_ALERT;
    private static final Color BLAST = ConsoleTheme.STATUS_WARN;
    private final transient ConsoleModel model;

    public TopologyPanel(ConsoleModel model) {
        this.model = model;
        setPreferredSize(new Dimension(920, 540));
        setBackground(ConsoleTheme.BG);
        setForeground(ConsoleTheme.TEXT);
        model.onChange(() -> {
            revalidate();
            repaint();
        });
    }

    @Override
    public Dimension getPreferredSize() {
        ConsoleSnapshot data = model.data();
        if (data == null) {
            return super.getPreferredSize();
        }
        TopologyModel t = TopologyModel.of(data);
        int rows = Math.max(t.workloads().size(), t.services().size());
        int minH = Math.max(540, 80 + rows * 88 + 140);
        return new Dimension(920, minH);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            ConsoleSnapshot data = model.data();
            if (data == null) {
                g.setFont(ConsoleTheme.FONT_BODY);
                g.setColor(ConsoleTheme.TEXT_MUTED);
                g.drawString("No data yet: " + model.connectionDetail(), 24, 36);
                return;
            }
            paintGraph(g, TopologyModel.of(data));
            if (model.stale()) {
                paintStaleOverlay(g);
            }
        } finally {
            g.dispose();
        }
    }

    private void paintStaleOverlay(Graphics2D g) {
        g.setColor(new Color(15, 20, 26, 195));
        g.fillRect(0, 0, getWidth(), getHeight());
        String msg = "[STALE] " + model.connectionDetail();
        g.setFont(ConsoleTheme.FONT_TITLE.deriveFont(15f));
        FontMetrics fm = g.getFontMetrics();
        int boxW = Math.min(getWidth() - 48, fm.stringWidth(msg) + 40);
        int boxH = 44;
        int bx = Math.max(24, (getWidth() - boxW) / 2);
        int by = Math.max(24, (getHeight() - boxH) / 2);
        g.setColor(ConsoleTheme.SURFACE);
        g.fillRoundRect(bx, by, boxW, boxH, 8, 8);
        g.setColor(ConsoleTheme.STATUS_WARN);
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(bx, by, boxW, boxH, 8, 8);
        g.setStroke(new BasicStroke(1f));
        g.drawString(msg, bx + 20, by + (boxH - fm.getHeight()) / 2 + fm.getAscent());
    }

    private void paintGraph(Graphics2D g, TopologyModel t) {
        int w = getWidth();
        int h = getHeight();
        int legendH = 114;
        int legendTop = Math.max(240, h - legendH - 16);
        int leftX = 36;
        int boxW = 228;
        int rightX = Math.max(leftX + 380, w - boxW - 36);
        Map<String, int[]> left = layout(t.workloads(), leftX, legendTop);
        Map<String, int[]> right = layout(t.services(), rightX, legendTop);

        g.setFont(ConsoleTheme.FONT_SMALL.deriveFont(Font.BOLD, 11f));
        g.setColor(ConsoleTheme.TEXT_MUTED);
        g.drawString("WORKLOADS", leftX, 26);
        g.drawString("SERVICES", rightX, 26);

        g.setFont(ConsoleTheme.FONT_SMALL);
        FontMetrics fm = g.getFontMetrics();

        Map<String, Integer> perPair = new HashMap<>();
        for (TopologyModel.Link l : t.links()) {
            int[] a = left.get(l.edge().sourceIdentity());
            int[] b = right.get(l.edge().serviceId());
            if (a == null || b == null) {
                continue;
            }
            String pair = l.edge().toString();
            int offset = perPair.merge(pair, 1, Integer::sum) * 8 - 8;
            int x1 = a[0] + boxW;
            int y1 = a[1] + 22 + offset;
            int x2 = b[0];
            int y2 = b[1] + 22 + offset;
            Color c = colour(l.kind());
            g.setColor(c);
            g.setStroke(stroke(l.kind()));
            double cx1 = x1 + (x2 - x1) * 0.45;
            double cx2 = x2 - (x2 - x1) * 0.45;
            Path2D.Double curve = new Path2D.Double();
            curve.moveTo(x1, y1);
            curve.curveTo(cx1, y1, cx2, y2, x2, y2);
            g.draw(curve);
            g.setStroke(new BasicStroke(1f));

            String tag = l.kind().symbol + " " + shortLabel(l.kind());
            int tw = fm.stringWidth(tag);
            int mx = (x1 + x2) / 2 - tw / 2;
            int my = (y1 + y2) / 2;
            g.setColor(ConsoleTheme.BG);
            g.fillRoundRect(mx - 6, my - fm.getAscent() - 2, tw + 12, fm.getHeight() + 4, 4, 4);
            g.setColor(ConsoleTheme.BORDER);
            g.drawRoundRect(mx - 6, my - fm.getAscent() - 2, tw + 12, fm.getHeight() + 4, 4, 4);
            g.setColor(c);
            g.drawString(tag, mx, my);
        }

        for (TopologyModel.Node n : t.workloads()) {
            node(g, n, left.get(n.id()), boxW, "workload");
        }
        for (TopologyModel.Node n : t.services()) {
            node(g, n, right.get(n.id()), boxW, "service");
        }

        int ipY = 26;
        g.setFont(ConsoleTheme.FONT_MONO);
        for (String ip : t.ipRestrictions()) {
            int ipW = g.getFontMetrics().stringWidth("IP " + ip) + 16;
            int ipX = Math.max(leftX + boxW + 16, w / 2 - ipW / 2);
            g.setColor(ConsoleTheme.SURFACE);
            g.fillRoundRect(ipX, ipY - 13, ipW, 20, 4, 4);
            g.setColor(ConsoleTheme.STATUS_ALERT);
            g.drawRoundRect(ipX, ipY - 13, ipW, 20, 4, 4);
            g.drawString("IP " + ip, ipX + 8, ipY + 1);
            ipY += 24;
        }

        legend(g, legendTop, Math.max(460, w - 48));
    }

    private static Map<String, int[]> layout(List<TopologyModel.Node> nodes, int x, int bottom) {
        Map<String, int[]> m = new HashMap<>();
        int gap = Math.max(66, Math.min(92, (bottom - 48) / Math.max(1, nodes.size())));
        int y = 42;
        for (TopologyModel.Node n : nodes) {
            m.put(n.id(), new int[] {x, y});
            y += gap;
        }
        return m;
    }

    private static void node(Graphics2D g, TopologyModel.Node n, int[] at, int w, String kind) {
        int h = 42 + 16 * n.markers().size();
        g.setColor(ConsoleTheme.SURFACE);
        g.fillRoundRect(at[0], at[1], w, h, 8, 8);
        g.setColor(n.quarantined() ? DENIED : ConsoleTheme.BORDER);
        g.setStroke(new BasicStroke(n.quarantined() ? 2f : 1f));
        g.drawRoundRect(at[0], at[1], w, h, 8, 8);
        g.setStroke(new BasicStroke(1f));

        g.setFont(ConsoleTheme.FONT_BOLD);
        g.setColor(ConsoleTheme.TEXT);
        g.drawString(kind + ": " + n.id(), at[0] + 12, at[1] + 25);

        int y = at[1] + 42;
        g.setFont(ConsoleTheme.FONT_SMALL);
        for (String mark : n.markers()) {
            g.setColor(mark.equals(TopologyModel.QUARANTINED) ? DENIED : ConsoleTheme.TEXT_MUTED);
            g.drawString(mark, at[0] + 12, y);
            y += 16;
        }
    }

    private void legend(Graphics2D g, int top, int boxW) {
        int x = 24;
        int boxH = 110;
        g.setColor(ConsoleTheme.SURFACE);
        g.fillRoundRect(x, top, boxW, boxH, 8, 8);
        g.setColor(ConsoleTheme.BORDER);
        g.drawRoundRect(x, top, boxW, boxH, 8, 8);

        g.setFont(ConsoleTheme.FONT_SMALL);
        FontMetrics fm = g.getFontMetrics();
        int y = top + 14;
        int lx = x + 14;
        for (TopologyModel.LinkKind k : TopologyModel.LinkKind.values()) {
            g.setColor(colour(k));
            g.setStroke(stroke(k));
            g.drawLine(lx, y + 4, lx + 36, y + 4);
            g.setStroke(new BasicStroke(1f));
            g.setColor(ConsoleTheme.TEXT_MUTED);
            g.drawString(k.symbol + " " + k.label, lx + 46, y + 9);
            y += fm.getHeight() + 3;
        }
        g.setColor(ConsoleTheme.TEXT_MUTED);
        g.drawString(TopologyModel.QUARANTINED + " / " + TopologyModel.DENIALS + ": node markers", lx, y + 8);
    }

    private static String shortLabel(TopologyModel.LinkKind k) {
        return switch (k) {
            case APPROVED -> "approved";
            case CANDIDATE -> "candidate";
            case DENIED -> "denied";
            case BLAST_RADIUS -> "potential blast radius";
        };
    }

    private static Color colour(TopologyModel.LinkKind k) {
        return switch (k) {
            case APPROVED -> APPROVED;
            case CANDIDATE -> CANDIDATE;
            case DENIED -> DENIED;
            case BLAST_RADIUS -> BLAST;
        };
    }

    private static Stroke stroke(TopologyModel.LinkKind k) {
        return switch (k) {
            case APPROVED -> new BasicStroke(2f);
            case CANDIDATE -> new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] {8f, 6f}, 0f);
            case DENIED -> new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] {2f, 4f}, 0f);
            case BLAST_RADIUS -> new BasicStroke(3.5f);
        };
    }
}
