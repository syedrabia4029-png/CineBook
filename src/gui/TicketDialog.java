/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;

/**
 *
 * @author hammadullah
 */
import model.Booking;
import javax.swing.*;
import java.awt.*;

// Implemented by: [Member name] (Roll No: [roll no])
public class TicketDialog extends JDialog {
    public TicketDialog(Window owner, Booking b) { this(owner, b, ""); }

    public TicketDialog(Window owner, Booking b, String snacks) {
        super(owner, "Booking Confirmed", ModalityType.APPLICATION_MODAL);
        add(new JComponent() {
            { setPreferredSize(new Dimension(420,520)); }
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = UIHelper.smooth(g);
                g2.setColor(UIHelper.BG); g2.fillRect(0,0,420,520);
                g2.setColor(UIHelper.GREEN); g2.setFont(UIHelper.font(20,true));
                g2.drawString("Your booking is confirmed!", 70, 40);
                g2.setColor(Color.WHITE); g2.fillRoundRect(40,60,340,430,24,24);
                g2.setColor(UIHelper.RED); g2.fillRoundRect(40,60,340,70,24,24);
                g2.setColor(Color.WHITE); g2.drawString(b.getMovieTitle(), 62, 102);
                String[][] rows = {{"Booking ID", b.getBookingId()}, {"Customer", b.getUsername()},
                    {"Show time", b.getShowTime()}, {"Seats", b.getSeats()},
                    {"Total", "Rs. " + String.format("%.0f", b.getTotalPrice())}, {"Booked at", b.getBookedAt()}, {"Snacks", snacks.isEmpty() ? "None" : snacks}};
                int y = 168;
                for (String[] r : rows) {
                    g2.setFont(UIHelper.font(13,false)); g2.setColor(UIHelper.MUTED); g2.drawString(r[0], 62, y);
                    g2.setFont(UIHelper.font(14,true)); g2.setColor(UIHelper.BG); g2.drawString(r[1], 180, y);
                    y += 34;
                }
                g2.setColor(UIHelper.BG); g2.fillOval(26,370,28,28); g2.fillOval(366,370,28,28);
                int x = 70;
                for (char ch : (b.getBookingId() + b.getSeats() + b.getBookingId()).toCharArray()) {
                    if (x > 340) break;
                    g2.fillRect(x,405,1 + ch % 4,58); x += 4 + ch % 5;
                }
                g2.dispose();
            }
        });
        pack(); setLocationRelativeTo(owner);
    }
}
