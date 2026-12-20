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
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import javax.swing.border.Border;

// Implemented by: [Member name] (Roll No: [roll no])
public class CustomerDashboard extends JFrame {
    private final BookingService service;
    private final Customer customer;
    private final JPanel cards = UIHelper.panel(new GridLayout(0,3,18,18), UIHelper.BG, 4);
    private final JTextField search = new JTextField(16);
    private String genre = "All";

    public CustomerDashboard(BookingService service, Customer customer) {
        this.service = service; this.customer = customer;
        UIHelper.frame(this, 1180, 720);
        // ---- sidebar ----
        JPanel side = UIHelper.panel(new BorderLayout(), UIHelper.PANEL, 20);
        side.setPreferredSize(new Dimension(210, 0));
        JPanel menu = UIHelper.panel(new GridLayout(0,1,0,12), UIHelper.PANEL, 0);
        menu.add(UIHelper.logo());
        menu.add(UIHelper.button("Now Showing", UIHelper.GOLD));
        JButton mine = UIHelper.button("My Bookings", UIHelper.FIELD);
        mine.addActionListener(e -> showBookings()); menu.add(mine);
        JPanel user = UIHelper.panel(new GridLayout(0,1,0,10), UIHelper.PANEL, 0);
        user.add(UIHelper.label("Signed in as " + customer.getUsername(), 12, false, UIHelper.MUTED));
        JButton out = UIHelper.button("Logout", UIHelper.RED);
        out.addActionListener(e -> { new WelcomeFrame(service).setVisible(true); dispose(); });
        user.add(out);
        side.add(menu, BorderLayout.NORTH); side.add(user, BorderLayout.SOUTH);
        // ---- top bar: greeting + search ----
        UIHelper.field(search);
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { rebuild(); }
            public void removeUpdate(DocumentEvent e) { rebuild(); }
            public void changedUpdate(DocumentEvent e) { rebuild(); }
        });
        JPanel bar = UIHelper.panel(new BorderLayout(), UIHelper.BG, 0);
        JLabel hi = UIHelper.label(customer.getWelcomeMessage(), 22, true, Color.WHITE);
        hi.setFont(UIHelper.serif(22));
        bar.add(hi, BorderLayout.WEST); bar.add(search, BorderLayout.EAST);
        // ---- hero + genre chips ----
        java.util.List<Movie> all = service.getMovies();
        JPanel top = UIHelper.panel(new BorderLayout(0,14), UIHelper.BG, 0);
        if (!all.isEmpty()) top.add(hero(all.get(0)), BorderLayout.NORTH);
        JPanel chips = UIHelper.panel(new FlowLayout(FlowLayout.LEFT, 8, 0), UIHelper.BG, 0);
        java.util.Set<String> genres = new java.util.LinkedHashSet<>();
        genres.add("All");
        for (Movie m : all) genres.add(m.getGenre());
        java.util.List<JButton> chipButtons = new java.util.ArrayList<>();
        for (String g : genres) {
            JButton c = UIHelper.button(g, g.equals("All") ? UIHelper.GOLD : UIHelper.FIELD);
            c.setFont(UIHelper.font(12, true)); chipButtons.add(c);
            c.addActionListener(e -> {
                genre = g;
                for (JButton o : chipButtons) {
                    boolean on = o.getText().equals(g);
                    o.setBackground(on ? UIHelper.GOLD : UIHelper.FIELD);
                    o.setForeground(on ? UIHelper.BG : Color.WHITE);
                }
                rebuild();
            });
            chips.add(c);
        }
        top.add(UIHelper.heading("Now Showing"), BorderLayout.CENTER);
        top.add(chips, BorderLayout.SOUTH);
        // ---- scrolling page ----
        JPanel below = UIHelper.panel(new BorderLayout(), UIHelper.BG, 0);
        below.add(cards, BorderLayout.NORTH);
        JPanel page = UIHelper.panel(new BorderLayout(0,16), UIHelper.BG, 0);
        page.add(top, BorderLayout.NORTH); page.add(below, BorderLayout.CENTER);
        JScrollPane scroll = new JScrollPane(page);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent e) {
                int cols = Math.max(1, scroll.getViewport().getWidth() / 280);
                ((GridLayout) cards.getLayout()).setColumns(cols);
                cards.revalidate();
            }
        });
        scroll.setBorder(null); scroll.getVerticalScrollBar().setUnitIncrement(18);
        JPanel main = UIHelper.panel(new BorderLayout(0,16), UIHelper.BG, 22);
        main.add(bar, BorderLayout.NORTH); main.add(scroll, BorderLayout.CENTER);
        add(side, BorderLayout.WEST); add(main, BorderLayout.CENTER);
        UIHelper.clear(cards, top, chips, below, page, main, bar);
        scroll.setOpaque(false); scroll.getViewport().setOpaque(false);
        rebuild();
    }
    private void rebuild() {
        cards.removeAll();
        String q = search.getText().trim().toLowerCase();
        for (Movie m : service.getMovies())
            if ((genre.equals("All") || m.getGenre().equals(genre)) && m.getTitle().toLowerCase().contains(q)) {
                JPanel holder = new JPanel(new GridBagLayout());   // keeps each card at its own fixed size
                holder.setOpaque(false); holder.add(card(m)); cards.add(holder);
            }
        cards.revalidate(); cards.repaint();
    }
    private JPanel hero(Movie m) {
        JPanel h = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                UIHelper.drawPoster(g, m.getId(), m.getTitle(), 0, 0, getWidth(), getHeight());
                Graphics2D g2 = UIHelper.smooth(g);
                g2.setPaint(new GradientPaint(0, 0, new Color(11,12,18,250), getWidth() * 0.8f, 0, new Color(11,12,18,70)));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
            }
        };
        h.setPreferredSize(new Dimension(0, 230));
        JPanel c = UIHelper.panel(new GridLayout(0,1,0,6), UIHelper.BG, 30);
        c.setOpaque(false);
        c.add(UIHelper.label("FEATURED TONIGHT", 12, true, UIHelper.GOLD));
        JLabel t = UIHelper.label(m.getTitle(), 40, true, Color.WHITE);
        t.setFont(UIHelper.serif(40)); c.add(t);
        c.add(UIHelper.label(m.getGenre() + "   |   " + m.getDurationMinutes() + " min   |   Rs. " + (int) m.getTicketPrice(), 14, false, new Color(210,210,220)));
        String last = null;
        for (String s : BookingService.TIME_SLOTS) last = s;
        final String evening = last;
        JButton book = UIHelper.button("Book Tonight at " + evening, UIHelper.GOLD);
        book.addActionListener(e -> new SeatSelectionDialog(this, service, customer, m, service.getShowtime(m.getId(), evening)).setVisible(true));
        JPanel row = UIHelper.panel(new FlowLayout(FlowLayout.LEFT, 0, 0), UIHelper.BG, 0);
        row.setOpaque(false); row.add(book); c.add(row);
        h.add(c, BorderLayout.WEST);
        return h;
    }
    private JPanel card(Movie m) {
        JPanel card = UIHelper.panel(new BorderLayout(0,8), UIHelper.PANEL, 0);
        Border idle = BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(85,74,46), 2), BorderFactory.createEmptyBorder(8,8,8,8));
        Border hover = BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UIHelper.GOLD_LIGHT, 2), BorderFactory.createEmptyBorder(8,8,8,8));
        card.setBorder(idle);
        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { card.setBorder(hover); }
            public void mouseExited(MouseEvent e) { if (!card.contains(e.getPoint())) card.setBorder(idle); }
        });
        card.add(new JComponent() {
            { setPreferredSize(new Dimension(230,330)); }
            protected void paintComponent(Graphics g) {
                UIHelper.drawPoster(g, m.getId(), m.getTitle(), 0, 0, getWidth(), getHeight());
                Graphics2D g2 = UIHelper.smooth(g);
                String p = "Rs. " + (int) m.getTicketPrice();
                g2.setFont(UIHelper.font(12, true));
                int bw = g2.getFontMetrics().stringWidth(p) + 18;
                g2.setColor(UIHelper.GOLD); g2.fillRoundRect(getWidth() - bw - 10, 10, bw, 24, 24, 24);
                g2.setColor(UIHelper.BG); g2.drawString(p, getWidth() - bw - 1, 27);
                g2.dispose();
            }
        }, BorderLayout.NORTH);
        JPanel info = UIHelper.panel(new GridLayout(0,1,0,2), UIHelper.PANEL, 0);
        JLabel name = UIHelper.label(m.getTitle(), 14, true, Color.WHITE);
        name.setFont(UIHelper.serif(14));
        info.add(name);
        info.add(UIHelper.label(m.getGenre() + "  |  " + m.getDurationMinutes() + " min", 12, false, UIHelper.MUTED));
        card.add(info);
        JPanel times = UIHelper.panel(new GridLayout(1,0,6,0), UIHelper.PANEL, 0);
        for (String slot : BookingService.TIME_SLOTS) {
            JButton b = UIHelper.button(slot, UIHelper.FIELD);
            b.setFont(UIHelper.font(11,true)); b.setBorder(BorderFactory.createEmptyBorder(7,2,7,2));
            b.addActionListener(e -> new SeatSelectionDialog(this, service, customer, m,
                    service.getShowtime(m.getId(), slot)).setVisible(true));
            times.add(b);
        }
        card.add(times, BorderLayout.SOUTH);
        card.setPreferredSize(new Dimension(250, 450));
        return card;
    }
    private void showBookings() {
        DefaultTableModel model = UIHelper.model("ID","Movie","Time","Seats","Total");
        JTable t = new JTable(model);
        java.util.List<Booking> list = new java.util.ArrayList<>();
        Runnable load = () -> {
            list.clear(); list.addAll(service.getBookingsFor(customer.getUsername())); model.setRowCount(0);
            for (Booking b : list) model.addRow(new Object[]{b.getBookingId(), b.getMovieTitle(), b.getShowTime(), b.getSeats(), b.getTotalPrice()});
        };
        load.run();
        JDialog d = new JDialog(this, "My Bookings", true);
        JButton view = UIHelper.button("View Ticket", UIHelper.GOLD), cancel = UIHelper.button("Cancel Booking", UIHelper.RED);
        view.addActionListener(e -> { int r = t.getSelectedRow(); if (r >= 0) new TicketDialog(d, list.get(r)).setVisible(true); });
        cancel.addActionListener(e -> {
            int r = t.getSelectedRow();
            if (r < 0) { JOptionPane.showMessageDialog(d, "Select a booking first."); return; }
            if (JOptionPane.showConfirmDialog(d, "Cancel this booking?", "Confirm", JOptionPane.YES_NO_OPTION) != 0) return;
            try { service.cancelBooking(list.get(r).getBookingId(), customer.getUsername()); load.run(); }
            catch (InvalidInputException ex) { JOptionPane.showMessageDialog(d, ex.getMessage()); }
        });
        JPanel btns = UIHelper.panel(new FlowLayout(FlowLayout.RIGHT, 10, 0), UIHelper.PANEL, 10);
        btns.add(view); btns.add(cancel);
        d.add(UIHelper.table(t)); d.add(btns, BorderLayout.SOUTH);
        d.setSize(720, 420); d.setLocationRelativeTo(this); d.setVisible(true);
    }
}
