/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;

/**
 *
 * @author hammadullah
 */
import model.*;
import service.BookingService;
import javax.swing.*;
import java.awt.*;

// Implemented by: [Member name] (Roll No: [roll no])
public class LoginFrame extends JFrame {
    private final BookingService service;
    private final String role;
    private final JTextField username = new JTextField(20);
    private final JPasswordField password = new JPasswordField(20);

    public LoginFrame(BookingService service, String role) {
        this.service = service; this.role = role;
        UIHelper.frame(this, 1000, 650);
        UIHelper.field(username); UIHelper.field(password);
        JPanel card = UIHelper.panel(new GridLayout(0,1,0,8), UIHelper.BG, 32);
        card.add(UIHelper.label(role + " Login", 26, true, Color.WHITE));
        card.add(UIHelper.label("Username", 12, false, UIHelper.MUTED)); card.add(username);
        card.add(UIHelper.label("Password", 12, false, UIHelper.MUTED)); card.add(password);
        JButton login = UIHelper.button("Login", UIHelper.RED);
        login.addActionListener(e -> doLogin()); password.addActionListener(e -> doLogin());
        card.add(login);
        if (role.equals("Customer")) {
            JButton reg = UIHelper.button("Create Account", UIHelper.FIELD);
            reg.addActionListener(e -> register()); card.add(reg);
        }
        JButton back = UIHelper.button("Back", UIHelper.FIELD);
        back.addActionListener(e -> { new WelcomeFrame(service).setVisible(true); dispose(); });
        card.add(back);
        JPanel wall = UIHelper.backdrop(); wall.add(card); add(wall);
    }
    private void doLogin() {
        User u = service.login(username.getText().trim(), new String(password.getPassword()), role);
        if (u == null) { JOptionPane.showMessageDialog(this, "Invalid username or password."); return; }
        if (u instanceof Admin) new AdminDashboard(service, (Admin) u).setVisible(true);
        else new CustomerDashboard(service, (Customer) u).setVisible(true);
        dispose();
    }
    private void register() {
        JTextField name = new JTextField(), user = new JTextField();
        JPasswordField pass = new JPasswordField();
        Object[] form = {"Full name", name, "Username", user, "Password", pass};
        if (JOptionPane.showConfirmDialog(this, form, "Create Account", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        boolean ok = service.registerCustomer(name.getText(), user.getText(), new String(pass.getPassword()));
        JOptionPane.showMessageDialog(this, ok ? "Account created!" : "Fill every field and use a new username.");
    }
}
