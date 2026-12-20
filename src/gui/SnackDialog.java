package gui;
import javax.swing.*;
import java.awt.*;

// Implemented by: [Member name] (Roll No: [roll no])
// Snack menu window: choose items and quantities, then continue to payment.
public class SnackDialog extends JDialog {
    private static final String[] NAMES = {"Small Popcorn", "Large Popcorn", "Nachos", "Fries", "Soft Drink", "Combo"};
    private static final int[] PRICES = {250, 350, 300, 250, 200, 500};
    private static final String[] INFO = {"Salted, 80 g", "Salted or caramel, 150 g", "With cheese dip", "Crispy and hot",
        "Any flavour, 500 ml", "Large popcorn + 2 drinks"};
    private final int[] qty = new int[NAMES.length];
    private final JLabel[] qtyLabels = new JLabel[NAMES.length];
    private final JLabel totalLabel = UIHelper.label("", 20, true, UIHelper.GOLD);
    private boolean continued = false;

    public SnackDialog(Window owner) {
        super(owner, "Snack Bar", ModalityType.APPLICATION_MODAL);
        JPanel list = UIHelper.panel(new GridLayout(0, 2, 14, 14), UIHelper.PANEL, 0);
        for (int i = 0; i < NAMES.length; i++) list.add(row(i));
        JButton skip = UIHelper.button("No Snacks", UIHelper.FIELD), next = UIHelper.button("Continue to Payment", UIHelper.GOLD);
        skip.addActionListener(e -> { java.util.Arrays.fill(qty, 0); continued = true; dispose(); });
        next.addActionListener(e -> { continued = true; dispose(); });
        JPanel buttons = UIHelper.panel(new FlowLayout(FlowLayout.RIGHT, 8, 0), UIHelper.PANEL, 0);
        buttons.add(skip); buttons.add(next);
        JPanel south = UIHelper.panel(new BorderLayout(), UIHelper.PANEL, 0);
        south.add(totalLabel, BorderLayout.WEST); south.add(buttons, BorderLayout.EAST);
        JPanel root = UIHelper.panel(new BorderLayout(0, 16), UIHelper.PANEL, 24);
        root.add(UIHelper.heading("Snack Bar"), BorderLayout.NORTH);
        root.add(list); root.add(south, BorderLayout.SOUTH);
        add(root); update();
        setSize(700, 470); setLocationRelativeTo(owner);
    }
    private JPanel row(int i) {
        JPanel card = UIHelper.panel(new BorderLayout(10, 0), UIHelper.FIELD, 12);
        JPanel text = UIHelper.panel(new GridLayout(0, 1, 0, 3), UIHelper.FIELD, 0);
        JLabel name = UIHelper.label(NAMES[i], 15, true, Color.WHITE);
        name.setFont(UIHelper.serif(15));
        text.add(name);
        text.add(UIHelper.label(INFO[i], 11, false, UIHelper.MUTED));
        text.add(UIHelper.label("Rs. " + PRICES[i], 13, true, UIHelper.GOLD));
        qtyLabels[i] = UIHelper.label("0", 15, true, Color.WHITE);
        JButton minus = UIHelper.button("-", UIHelper.PANEL), plus = UIHelper.button("+", UIHelper.GOLD);
        minus.addActionListener(e -> change(i, -1)); plus.addActionListener(e -> change(i, 1));
        JPanel stepper = UIHelper.panel(new FlowLayout(FlowLayout.RIGHT, 6, 12), UIHelper.FIELD, 0);
        stepper.add(minus); stepper.add(qtyLabels[i]); stepper.add(plus);
        card.add(text); card.add(stepper, BorderLayout.EAST);
        return card;
    }
    private void change(int i, int delta) {
        qty[i] = Math.max(0, Math.min(10, qty[i] + delta));
        qtyLabels[i].setText("" + qty[i]);
        update();
    }
    private void update() { totalLabel.setText("Snacks: Rs. " + (long) getSnackCost()); }
    public boolean isContinued() { return continued; }
    public double getSnackCost() {
        double sum = 0;
        for (int i = 0; i < qty.length; i++) sum += qty[i] * PRICES[i];
        return sum;
    }
    public String getSnackText() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < qty.length; i++)
            if (qty[i] > 0) sb.append(sb.length() > 0 ? ", " : "").append(qty[i]).append(" ").append(NAMES[i]);
        return sb.toString();
    }
}
