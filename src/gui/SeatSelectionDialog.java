/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;

/**
 *
 * @author hammadullah
 */
import exception.SeatUnavailableException;
import model.*;
import service.BookingService;
import javax.swing.*;
import java.awt.*;
import java.util.*;

// Implemented by: [Member name] (Roll No: [roll no])
public class SeatSelectionDialog extends JDialog {
    private final BookingService service;
    private final Customer customer;
    private final Movie movie;
    private final Showtime showtime;
    private final Set<String> selected = new LinkedHashSet<>();
    private final JTextField coupon = new JTextField(8);
    private Discountable applied;
    private final JLabel summary = UIHelper.label("", 14, false, Color.WHITE);

    public SeatSelectionDialog(Window owner, BookingService service, Customer customer, Movie movie, Showtime showtime) {
        super(owner, "Choose Your Seats", ModalityType.APPLICATION_MODAL);
        this.service = service; this.customer = customer; this.movie = movie; this.showtime = showtime;
        setSize(920, 600); setLocationRelativeTo(owner);

        JPanel hall = UIHelper.panel(new BorderLayout(0,16), UIHelper.BG, 24);
        hall.add(new JComponent() {
            { setPreferredSize(new Dimension(500,60)); }
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = UIHelper.smooth(g);
                g2.setColor(UIHelper.BLUE); g2.setStroke(new BasicStroke(5));
                g2.drawArc(30, 12, getWidth()-60, 70, 20, 140);
                g2.setColor(UIHelper.MUTED); g2.drawString("SCREEN", getWidth()/2-24, 52);
                g2.dispose();
            }
        }, BorderLayout.NORTH);
        JPanel grid = UIHelper.panel(new GridLayout(showtime.getRows(), 0, 0, 10), UIHelper.BG, 0);
        for (int r = 0; r < showtime.getRows(); r++) {
            JPanel row = UIHelper.panel(new GridLayout(1,0,8,0), UIHelper.BG, 0);
            for (int c = 0; c < showtime.getColumns(); c++) {
                if (c == showtime.getColumns()/2) row.add(UIHelper.label("", 1, false, UIHelper.BG)); // aisle
                Seat seat = showtime.getSeat(r, c);
                Color free = seat instanceof VipSeat ? UIHelper.GOLD : UIHelper.BLUE;
                JButton b = UIHelper.button(seat.getLabel(), free);
                b.setBorder(null); b.setEnabled(!seat.isBooked());
                b.addActionListener(e -> {
                    if (!selected.remove(seat.getLabel())) selected.add(seat.getLabel());
                    boolean on = selected.contains(seat.getLabel());
                    b.setBackground(on ? UIHelper.GREEN : free);
                    update();
                });
                row.add(b);
            }
            grid.add(row);
        }
        hall.add(grid);
        hall.add(UIHelper.label("Gold: VIP   Blue: Regular   Green: Selected   Grey: Booked", 12, false, UIHelper.MUTED), BorderLayout.SOUTH);

        JPanel side = UIHelper.panel(new BorderLayout(0,12), UIHelper.PANEL, 22);
        side.setPreferredSize(new Dimension(270,0));
        side.add(UIHelper.label("Booking Summary", 18, true, UIHelper.GOLD), BorderLayout.NORTH);
        summary.setVerticalAlignment(SwingConstants.TOP); side.add(summary);
        UIHelper.field(coupon);
        JButton apply = UIHelper.button("Apply", UIHelper.FIELD);
        apply.addActionListener(e -> {
            applied = service.findCoupon(coupon.getText().trim());
            if (applied == null) JOptionPane.showMessageDialog(this, "Invalid coupon code.");
            update();
        });
        JPanel couponRow = UIHelper.panel(new BorderLayout(6,0), UIHelper.PANEL, 0);
        couponRow.add(coupon); couponRow.add(apply, BorderLayout.EAST);
        JButton pay = UIHelper.button("Confirm Booking", UIHelper.RED);
        pay.addActionListener(e -> confirm());
        JPanel south = UIHelper.panel(new GridLayout(0,1,0,8), UIHelper.PANEL, 0);
        south.add(UIHelper.label("Coupon code (try STUDENT10)", 11, false, UIHelper.MUTED));
        south.add(couponRow); south.add(pay);
        side.add(south, BorderLayout.SOUTH);
        add(hall); add(side, BorderLayout.EAST);
        update();
    }
    private void update() {
        double total = service.calculateTotal(movie, showtime, new ArrayList<>(selected));
        if (applied != null) total = applied.applyDiscount(total);
        summary.setText("<html><body style='width:160px'><h2>" + movie.getTitle() + "</h2>" + showtime.getTime()
            + "<br><br>Seats: " + (selected.isEmpty() ? "none" : String.join(", ", selected))
            + (applied != null ? "<br>Coupon: " + applied.getCode() : "") + "<h2>Rs. " + String.format("%.0f", total) + "</h2></body></html>");
    }
    private void confirm() {
        if (selected.isEmpty()) { JOptionPane.showMessageDialog(this, "Please select a seat."); return; }
        double total = service.calculateTotal(movie, showtime, new ArrayList<>(selected));
        if (applied != null) total = applied.applyDiscount(total);
        SnackDialog sd = new SnackDialog(this);
        sd.setVisible(true);
        if (!sd.isContinued()) return;
        PaymentDialog pd = new PaymentDialog(this, total, sd.getSnackCost(), sd.getSnackText());
        pd.setVisible(true);
        if (!pd.isPaid()) return;
        try {
            Booking b = service.bookSeats(customer, movie, showtime, new ArrayList<>(selected), applied, pd.getSnackCost());
            Window owner = getOwner(); dispose();
            new TicketDialog(owner, b, pd.getSnackText()).setVisible(true);
        } catch (SeatUnavailableException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
