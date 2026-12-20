/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package console;

import model.Admin;
import model.Customer;
import model.User;
import service.BookingService;

// Implemented by: [Qayoom Shaikh] (Roll No: [26SP-034-CS])
// The main menu of the program (menu-driven console interface).
public class ConsoleApp {
    private final BookingService service;
    private final ConsoleInput input = new ConsoleInput();
    private final Runnable guiLauncher;   // null when no GUI is available

    public ConsoleApp(BookingService service, Runnable guiLauncher) {
        this.service = service;
        this.guiLauncher = guiLauncher;
    }

    public void run() {
        System.out.println("=========================================");
        System.out.println("   CINEBOOK - CINEMA MANAGEMENT SYSTEM");
        System.out.println("=========================================");

        boolean running = true;
        while (running) {
            System.out.println("\n===== MAIN MENU =====");
            System.out.println("1. Customer login");
            System.out.println("2. Admin login");
            System.out.println("3. Create customer account");
            if (guiLauncher != null) {
                System.out.println("4. Open graphical interface (GUI)");
            }
            System.out.println("0. Exit");
            int choice = input.readInt("Choose an option: ");

            switch (choice) {
                case 1:
                    login("Customer");
                    break;
                case 2:
                    login("Admin");
                    break;
                case 3:
                    register();
                    break;
                case 4:
                    if (guiLauncher == null) {
                        System.out.println("Invalid option. Try again.");
                    } else {
                        System.out.println("Opening the GUI...");
                        guiLauncher.run();
                        running = false;
                    }
                    break;
                case 0:
                    System.out.println("Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    private void login(String role) {
        System.out.println("\n--- " + role + " Login ---");
        String username = input.readLine("Username: ");
        String password = input.readLine("Password: ");

        // A User reference can hold a Customer or an Admin object
        User user = service.login(username, password, role);
        if (user == null) {
            System.out.println("Invalid username or password.");
            return;
        }
        // polymorphism: each class gives its own welcome message
        System.out.println("\n" + user.getWelcomeMessage());

        if (user instanceof Admin) {
            new AdminMenu(service, input, (Admin) user).run();
        } else {
            new CustomerMenu(service, input, (Customer) user).run();
        }
    }

    private void register() {
        System.out.println("\n--- Create Customer Account ---");
        String name = input.readLine("Full name: ");
        String username = input.readLine("Username: ");
        String password = input.readLine("Password: ");
        if (service.registerCustomer(name, username, password)) {
            System.out.println("Account created. You can log in now.");
        } else {
            System.out.println("Could not create the account. Fill every "
                    + "field and choose a username that is not taken.");
        }
    }
}
