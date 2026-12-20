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

// Implemented by: [Member name] (Roll No: [roll no])
public class GuiLauncher {
    public static void start(BookingService service) {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception e) { System.out.println("Using default look."); }
        SwingUtilities.invokeLater(() -> new WelcomeFrame(service).setVisible(true));
    }
}
