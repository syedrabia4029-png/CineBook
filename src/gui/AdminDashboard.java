/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;

/**
 *
 * @author hammadullah
 */
import exception.InvalidInputException;
import model.*;
import service.BookingService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;

// Implemented by: [Member name] (Roll No: [roll no])
public class AdminDashboard extends JFrame {
    private final BookingService service;
    private final DefaultTableModel movies = UIHelper.model("ID","Title","Poster","Genre","Minutes","Price");
    private final DefaultTableModel bookings = UIHelper.model("ID","Customer","Movie","Time","Seats","Total");
    private final DefaultTableModel sales = UIHelper.model("Movie","Tickets","Revenue");
    private final JTable table = new JTable(movies);
    private final JTextField[] f = {new JTextField(12), new JTextField(8), new JTextField(5), new JTextField(6)};
    private int posterId = 0;
    private String posterTitle = "";
    private final JComponent preview = new JComponent() {
        { setPreferredSize(new Dimension(320, 0)); }
        protected void paintComponent(Graphics g) {
            if (posterId == 0) {
                g.setColor(UIHelper.MUTED); g.setFont(UIHelper.font(12, false));
                g.drawString("Select a movie to see its poster", 20, 40);
            } else {
                UIHelper.drawPoster(g, posterId, posterTitle, 10, 0, getWidth() - 10, Math.min(getHeight() - 10, (getWidth() - 10) * 3 / 2));
            }
        }
    };
    private final JLabel[] stats = {new JLabel(), new JLabel(), new JLabel()};

    public AdminDashboard(BookingService service, Admin admin) {
        this.service = service;
        UIHelper.frame(this, 1060, 680);
        CardLayout pages = new CardLayout();
        JPanel body = UIHelper.panel(pages, UIHelper.BG, 0);
        JPanel side = UIHelper.panel(new GridLayout(10,1,0,10), UIHelper.PANEL, 18);
        side.add(UIHelper.logo());
        body.add(moviePage(), "Movies");
        body.add(UIHelper.table(new JTable(bookings)), "Bookings");
        body.add(salesPage(), "Sales");
        for (String name : new String[]{"Movies","Bookings","Sales"}) {
            JButton b = UIHelper.button(name, UIHelper.FIELD);
            b.addActionListener(e -> pages.show(body, name)); side.add(b);
        }
        JButton out = UIHelper.button("Logout", UIHelper.RED);
        out.addActionListener(e -> { new WelcomeFrame(service).setVisible(true); dispose(); });
        side.add(out);

        JPanel cards = UIHelper.panel(new GridLayout(1,3,14,0), UIHelper.BG, 0);
        Color[] colors = {UIHelper.GOLD, UIHelper.GREEN, UIHelper.GOLD_LIGHT};
        for (int i = 0; i < 3; i++) {
            JPanel card = UIHelper.panel(new BorderLayout(), UIHelper.PANEL, 16);
            stats[i].setFont(UIHelper.serif(30)); stats[i].setForeground(colors[i]);
            String[] caps = {"TOTAL BOOKINGS", "TICKETS SOLD", "REVENUE"};
            card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,4,0,0,colors[i]),
                BorderFactory.createEmptyBorder(14,16,14,16)));
            card.add(UIHelper.label(caps[i], 11, true, UIHelper.MUTED), BorderLayout.NORTH);
            card.add(stats[i]); cards.add(card);
        }
        JPanel main = UIHelper.panel(new BorderLayout(0,14), UIHelper.BG, 18);
        JPanel top = UIHelper.panel(new GridLayout(2,1,0,8), UIHelper.BG, 0);
        top.add(UIHelper.label(admin.getWelcomeMessage(), 20, true, Color.WHITE)); top.add(cards);
        main.add(top, BorderLayout.NORTH); main.add(body);
        add(side, BorderLayout.WEST); add(main);
        UIHelper.clear(body, main, top, cards);
        refresh();
    }
    private JPanel moviePage() {
        JPanel page = UIHelper.panel(new BorderLayout(0,10), UIHelper.BG, 0);
        page.setOpaque(false);
        page.add(UIHelper.table(table));
        table.setRowHeight(90);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(2).setMaxWidth(70);
        table.getColumnModel().getColumn(2).setCellRenderer((t, v, sel, foc, r, c) -> new JComponent() {
            protected void paintComponent(Graphics g) {
                g.setColor(sel ? UIHelper.BLUE : UIHelper.PANEL); g.fillRect(0, 0, getWidth(), getHeight());
                UIHelper.drawPoster(g, (Integer) v, t.getValueAt(r, 1).toString(), 6, 4, getWidth() - 12, getHeight() - 8);
            }
        });
        page.add(preview, BorderLayout.EAST);
        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0) {
                int[] cols = {1, 3, 4, 5};
                for (int i = 0; i < 4; i++) f[i].setText(movies.getValueAt(r, cols[i]).toString());
                posterId = (Integer) movies.getValueAt(r, 0);
                posterTitle = movies.getValueAt(r, 1).toString();
                preview.repaint();
            }
        });
        JPanel form = UIHelper.panel(new FlowLayout(), UIHelper.PANEL, 8);
        String[] names = {"Title","Genre","Minutes","Price"};
        for (int i = 0; i < 4; i++) {
            UIHelper.field(f[i]); form.add(UIHelper.label(names[i], 12, false, UIHelper.MUTED)); form.add(f[i]);
        }
        for (String action : new String[]{"Add","Update","Delete"}) {
            JButton b = UIHelper.button(action, action.equals("Delete") ? UIHelper.RED : UIHelper.GOLD);
            b.addActionListener(e -> act(action)); form.add(b);
        }
        page.add(form, BorderLayout.SOUTH);
        return page;
    }
    private JPanel salesPage() {
        JPanel p = UIHelper.panel(new BorderLayout(0, 12), UIHelper.BG, 0);
        p.setOpaque(false);
        JScrollPane cs = new JScrollPane(chart());
        cs.setBorder(null); cs.setOpaque(false); cs.getViewport().setOpaque(false);
        JScrollPane ts = UIHelper.table(new JTable(sales));
        ts.setPreferredSize(new Dimension(0, 170));
        p.add(cs); p.add(ts, BorderLayout.SOUTH);
        return p;
    }
    // Bar chart of revenue per movie, drawn with Graphics2D from live sales data.
    private JComponent chart() {
        return new JComponent() {
            public Dimension getPreferredSize() { return new Dimension(400, 70 + service.getSalesByMovie().size() * 38); }
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = UIHelper.smooth(g);
                g2.setColor(UIHelper.PANEL); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.setFont(UIHelper.serif(16)); g2.setColor(Color.WHITE); g2.drawString("REVENUE BY MOVIE (Rs.)", 20, 32);
                Map<String, double[]> s = service.getSalesByMovie();
                g2.setFont(UIHelper.font(12, false));
                if (s.isEmpty()) { g2.setColor(UIHelper.MUTED); g2.drawString("No bookings yet.", 20, 64); g2.dispose(); return; }
                double max = 1;
                for (double[] v : s.values()) max = Math.max(max, v[1]);
                int y = 52;
                for (Map.Entry<String, double[]> e : s.entrySet()) {
                    int bw = (int) ((getWidth() - 330) * e.getValue()[1] / max);
                    g2.setColor(UIHelper.MUTED); g2.drawString(e.getKey(), 20, y + 17);
                    g2.setPaint(new GradientPaint(190, y, UIHelper.GOLD_LIGHT, 190 + Math.max(bw, 4), y, UIHelper.GOLD_DARK));
                    g2.fillRoundRect(190, y, Math.max(bw, 4), 26, 10, 10);
                    g2.setColor(Color.WHITE); g2.drawString("Rs. " + (long) e.getValue()[1], 198 + bw, y + 17);
                    y += 38;
                }
                g2.dispose();
            }
        };
    }
    private void act(String action) {
        int r = table.getSelectedRow();
        if (!action.equals("Add") && r < 0) { JOptionPane.showMessageDialog(this, "Select a movie first."); return; }
        int id = r < 0 ? 0 : (Integer) movies.getValueAt(r, 0);
        try {
            if (action.equals("Delete")) {
                if (JOptionPane.showConfirmDialog(this, "Delete this movie?", "Confirm", JOptionPane.YES_NO_OPTION) != 0) return;
                service.deleteMovie(id);
            } else {
                int min = Integer.parseInt(f[2].getText().trim());
                double price = Double.parseDouble(f[3].getText().trim());
                if (action.equals("Add")) service.addMovie(f[0].getText(), f[1].getText(), min, price);
                else service.updateMovie(id, f[0].getText(), f[1].getText(), min, price);
            }
            for (JTextField t : f) t.setText("");
            refresh();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Minutes and price must be numbers.");
        } catch (InvalidInputException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
    private void refresh() {
        movies.setRowCount(0); bookings.setRowCount(0); sales.setRowCount(0);
        for (Movie m : service.getMovies()) movies.addRow(new Object[]{m.getId(), m.getTitle(), m.getId(), m.getGenre(), m.getDurationMinutes(), m.getTicketPrice()});
        for (Booking b : service.getAllBookings()) bookings.addRow(new Object[]{b.getBookingId(), b.getUsername(), b.getMovieTitle(), b.getShowTime(), b.getSeats(), b.getTotalPrice()});
        for (Map.Entry<String,double[]> e : service.getSalesByMovie().entrySet()) sales.addRow(new Object[]{e.getKey(), (int) e.getValue()[0], e.getValue()[1]});
        stats[0].setText("" + service.getAllBookings().size());
        stats[1].setText("" + service.getTotalTickets());
        stats[2].setText("Rs. " + (long) service.getTotalRevenue());
    }
}
