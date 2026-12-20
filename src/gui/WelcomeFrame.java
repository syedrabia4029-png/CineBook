/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;

/**
 *
 * @author hammadullah
 */
import service.BookingService;
import javax.swing.*;
import java.awt.*;

// Implemented by: [Member name] (Roll No: [roll no])
public class WelcomeFrame extends JFrame {
    public WelcomeFrame(BookingService service) {
        UIHelper.frame(this, 1000, 650);
        JPanel card = UIHelper.panel(new GridLayout(0,1,0,12), UIHelper.BG, 36);
        card.add(UIHelper.label("CINEBOOK", 34, true, UIHelper.RED));
        card.add(UIHelper.label("Your seat is waiting.", 15, false, UIHelper.MUTED));
        for (String role : new String[]{"Customer","Admin"}) {
            JButton b = UIHelper.button(role + " Login", role.equals("Admin") ? UIHelper.FIELD : UIHelper.RED);
            b.addActionListener(e -> { new LoginFrame(service, role).setVisible(true); dispose(); });
            card.add(b);
        }
        JPanel back = UIHelper.backdrop(); back.add(card); add(back);
    }
}
