/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;

/**
 *
 * @author hammadullah
 */
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.util.*;

// Implemented by: [Member name] (Roll No: [roll no])
// Shared theme and custom-painted components.
public class UIHelper {
    public static final Color BG = new Color(24,25,30), PANEL = new Color(35,36,43), FIELD = new Color(50,51,60),
        GOLD = new Color(201,162,39), GOLD_LIGHT = new Color(244,214,120), GOLD_DARK = new Color(128,95,18),
        BLUE = new Color(108,110,124), GREEN = new Color(52,168,110),
        RED = new Color(170,30,40), MUTED = new Color(165,156,132), TAKEN = new Color(58,56,50);

    public static Font font(int size, boolean bold) { return new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size); }

    public static Font serif(int size) { return new Font("Georgia", Font.BOLD, size); }
    public static JLabel heading(String t) {
        JLabel l = new JLabel(t.toUpperCase()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g); g.setColor(GOLD); g.fillRect(0, getHeight() - 3, 64, 3);
            }
        };
        l.setFont(serif(22)); l.setForeground(Color.WHITE);
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0)); return l;
    }
    public static void clear(JComponent... parts) { for (JComponent c : parts) c.setOpaque(false); }
    // Black textured background: diagonal tiles, a soft gold glow on top and a dark vignette.
    public static JPanel textured() {
        return new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g); int w = getWidth(), h = getHeight();
                g2.setPaint(new GradientPaint(0, 0, new Color(48,49,57), 0, h, new Color(17,17,21))); g2.fillRect(0, 0, w, h);
                g2.setStroke(new BasicStroke(1.5f)); g2.setColor(new Color(212,175,55,20));
                for (int i = -h; i < w; i += 64) { g2.drawLine(i, 0, i + h, h); g2.drawLine(i + h, 0, i, h); }
                g2.setPaint(new GradientPaint(0, 0, new Color(212,175,55,40), 0, 300, new Color(212,175,55,0)));
                g2.fillRect(0, 0, w, 300);
                g2.setPaint(new RadialGradientPaint(new Point(w / 2, h / 2), Math.max(w, h) * 0.75f,
                    new float[]{0.4f, 1f}, new Color[]{new Color(0,0,0,0), new Color(0,0,0,140)}));
                g2.fillRect(0, 0, w, h); g2.dispose();
            }
        };
    }
    public static JLabel logo() {
        JLabel l = new JLabel("<html><span style='color:white'>CINE</span><span style='color:#D4AF37'>BOOK</span></html>");
        l.setFont(serif(26)); return l;
    }
    public static JLabel label(String text, int size, boolean bold, Color c) {
        JLabel l = new JLabel(text); l.setFont(font(size, bold)); l.setForeground(c); return l;
    }
    public static JButton button(String text, Color color) {
        JButton b = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                boolean gold = getBackground().equals(GOLD) && isEnabled();
                if (gold) g2.setPaint(new GradientPaint(0, 0, getModel().isRollover() ? Color.WHITE : GOLD_LIGHT, 0, getHeight(), GOLD_DARK));
                else g2.setColor(!isEnabled() ? TAKEN : getModel().isRollover() ? getBackground().brighter() : getBackground());
                g2.fillRoundRect(0,0,getWidth(),getHeight(),14,14);
                g2.dispose(); super.paintComponent(g);
            }
        };
        b.setBackground(color); b.setForeground(color == GOLD ? BG : Color.WHITE); b.setFont(font(13,true));
        b.setContentAreaFilled(false); b.setBorder(BorderFactory.createEmptyBorder(9,14,9,14));
        b.setFocusPainted(false); b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }
    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g2;
    }
    public static JPanel panel(LayoutManager layout, Color bg, int pad) {
        JPanel p = new JPanel(layout); p.setBackground(bg);
        p.setBorder(BorderFactory.createEmptyBorder(pad,pad,pad,pad)); return p;
    }
    public static void field(JTextField f) {
        f.setBackground(FIELD); f.setForeground(Color.WHITE); f.setCaretColor(GOLD);
        f.setBorder(BorderFactory.createEmptyBorder(9,10,9,10));
    }
    // Fills the box without stretching: scales the picture up evenly and crops what overflows.
    public static void drawCover(Graphics2D g2, Image img, int x, int y, int w, int h) {
        int iw = img.getWidth(null), ih = img.getHeight(null);
        if (iw <= 0 || ih <= 0) { g2.drawImage(img, x, y, w, h, null); return; }
        double k = Math.max((double) w / iw, (double) h / ih);
        int dw = (int) (iw * k), dh = (int) (ih * k);
        g2.drawImage(img, x + (w - dw) / 2, y + (h - dh) / 2, dw, dh, null);
    }
    private static final Map<Integer, Image> CACHE = new HashMap<>();
    private static Image poster(int id) {
        if (!CACHE.containsKey(id)) {
            File f = new File("posters/" + id + ".jpg");
            CACHE.put(id, f.exists() ? new ImageIcon(f.getPath()).getImage() : null);
        }
        return CACHE.get(id);
    }
    // Draws posters/<movieId>.jpg if it exists, otherwise a coloured poster.
    public static void drawPoster(Graphics g, int id, String title, int x, int y, int w, int h) {
        Graphics2D g2 = smooth(g);
        g2.clip(new RoundRectangle2D.Float(x,y,w,h,18,18));
        Image img = poster(id);
        if (img != null) {
            drawCover(g2, img, x, y, w, h);
        } else {
            Color c = Color.getHSBColor((id * 0.23f) % 1, 0.65f, 0.7f);
            g2.setPaint(new GradientPaint(x,y,c,x+w,y+h,BG)); g2.fillRect(x,y,w,h);
            g2.setColor(new Color(255,255,255,40)); g2.fillOval(x+w/3,y+h/8,w,w);
            g2.setColor(Color.WHITE); g2.setFont(font(Math.max(12,w/10),true));
            int ty = y + h - 40;
            for (String word : title.split(" ")) { g2.drawString(word, x+10, ty); ty += g2.getFontMetrics().getHeight(); }
        }
        g2.dispose();
    }
    // Images for the login/welcome wall come from the background/ folder (1.jpg, 2.jpg, ...).
    private static final Map<Integer, Image> BG_CACHE = new HashMap<>();
    private static Image bgImage(int i) {
        if (!BG_CACHE.containsKey(i)) {
            File f = new File("background/" + i + ".jpg");
            BG_CACHE.put(i, f.exists() ? new ImageIcon(f.getPath()).getImage() : null);
        }
        return BG_CACHE.get(i);
    }
    // Full-window wall of different posters; each background image is used once before any repeats.
    public static JPanel backdrop() {
        return new JPanel(new GridBagLayout()) {
            protected void paintComponent(Graphics g) {
                java.util.List<Integer> ids = new ArrayList<>();
                for (int i = 1; i <= 60; i++) if (bgImage(i) != null) ids.add(i);
                int w = 190, h = 266, n = 0;
                for (int y = 0; y < getHeight(); y += h + 6)
                    for (int x = 0; x < getWidth(); x += w + 6, n++) {
                        if (ids.isEmpty()) { drawPoster(g, n % 12 + 1, "CINEBOOK", x, y, w, h); continue; }
                        Graphics2D g2 = smooth(g);
                        g2.clip(new RoundRectangle2D.Float(x, y, w, h, 18, 18));
                        drawCover(g2, bgImage(ids.get(n % ids.size())), x, y, w, h);
                        g2.dispose();
                    }
                g.setColor(new Color(5,8,18,170)); g.fillRect(0,0,getWidth(),getHeight());
            }
        };
    }
    public static DefaultTableModel model(String... cols) {
        return new DefaultTableModel(cols,0) { public boolean isCellEditable(int r,int c) { return false; } };
    }
    public static JScrollPane table(JTable t) {
        t.setRowHeight(32); t.setBackground(PANEL); t.setForeground(Color.WHITE); t.setShowGrid(false);
        t.setSelectionBackground(GOLD_DARK); t.setSelectionForeground(Color.WHITE);
        t.getTableHeader().setBackground(FIELD); t.getTableHeader().setForeground(GOLD);
        JScrollPane s = new JScrollPane(t); s.getViewport().setBackground(PANEL);
        s.setBorder(BorderFactory.createEmptyBorder()); return s;
    }
    public static void frame(JFrame f, int w, int h) {
        f.setContentPane(textured()); f.setTitle("CineBook"); f.setSize(w,h); f.setLocationRelativeTo(null);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }
}
