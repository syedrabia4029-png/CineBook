/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import console.ConsoleApp;
import gui.GuiLauncher;
import service.BookingService;

public class Main {
    public static void main(String[] args) {
        BookingService service = new BookingService();

        // The menu-driven console is the main interface (compulsory).
        // Option 4 of its main menu opens the Swing GUI (bonus).
        new ConsoleApp(service, () -> GuiLauncher.start(service)).run();
    }
}

