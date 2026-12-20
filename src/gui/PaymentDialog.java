package gui;
import javax.swing.*;
import java.awt.*;

// Implemented by: [Member name] (Roll No: [roll no])
// Order summary (tickets + snacks) and a fake payment form. Nothing typed here is saved.
public class PaymentDialog extends JDialog {
    private final JComboBox<String> method = new JComboBox<>(new String[]{"Credit / Debit Card", "JazzCash / EasyPaisa"});
    private final JTextField number = new JTextField(), extra = new JTextField();
    private final double snackCost;
    private final String snackText;
    private boolean paid = false;

    public PaymentDialog(Window owner, double ticketTotal, double snackCost, String snackText) {
        super(owner, "Payment", ModalityType.APPLICATION_MODAL);
        this.snackCost = snackCost; this.snackText = snackText;
        UIHelper.field(number); UIHelper.field(extra);
        method.setBackground(UIHelper.FIELD); method.setForeground(Color.WHITE);
        JLabel summary = UIHelper.label("<html><body style='width:400px'>Tickets: <b>Rs. " + (long) ticketTotal + "</b><br>Snacks: "
            + (snackText.isEmpty() ? "none" : snackText + " - <b>Rs. " + (long) snackCost + "</b>")
            + "<br><br><span style='color:#D4AF37;font-size:16px'><b>Total to pay: Rs. " + (long) (ticketTotal + snackCost)
            + "</b></span></body></html>", 14, false, Color.WHITE);
        JPanel box = UIHelper.panel(new BorderLayout(), UIHelper.FIELD, 16);
        box.add(summary);
        JPanel grid = UIHelper.panel(new GridLayout(0, 2, 12, 10), UIHelper.PANEL, 0);
        grid.add(UIHelper.label("Payment method", 13, false, UIHelper.GOLD)); grid.add(method);
        grid.add(UIHelper.label("Card / mobile number", 13, false, Color.WHITE)); grid.add(number);
        grid.add(UIHelper.label("CVV (card) or PIN (wallet)", 13, false, Color.WHITE)); grid.add(extra);
        JPanel form = UIHelper.panel(new BorderLayout(0, 14), UIHelper.PANEL, 0);
        form.add(box, BorderLayout.NORTH); form.add(grid);
        JButton pay = UIHelper.button("Pay Now", UIHelper.GOLD), cancel = UIHelper.button("Cancel", UIHelper.FIELD);
        pay.addActionListener(e -> pay()); cancel.addActionListener(e -> dispose());
        JPanel buttons = UIHelper.panel(new FlowLayout(FlowLayout.RIGHT, 8, 0), UIHelper.PANEL, 0);
        buttons.add(cancel); buttons.add(pay);
        JPanel root = UIHelper.panel(new BorderLayout(0, 16), UIHelper.PANEL, 24);
        root.add(UIHelper.heading("Payment"), BorderLayout.NORTH);
        root.add(form); root.add(buttons, BorderLayout.SOUTH);
        add(root); setSize(520, 470); setLocationRelativeTo(owner);
    }
    private void pay() {
        String n = number.getText().replaceAll("\\s", ""), c = extra.getText().trim();
        boolean card = method.getSelectedIndex() == 0;
        boolean ok = card ? n.matches("\\d{16}") && c.matches("\\d{3}") : n.matches("03\\d{9}") && c.matches("\\d{4}");
        if (!ok) {
            JOptionPane.showMessageDialog(this, card ? "Enter a 16-digit card number and a 3-digit CVV."
                : "Enter an 11-digit mobile number (03XXXXXXXXX) and a 4-digit PIN.");
            return;
        }
        paid = true; dispose();
    }
    public boolean isPaid() { return paid; }
    public double getSnackCost() { return snackCost; }
    public String getSnackText() { return snackText; }
}
