/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package console;

import exception.InvalidInputException;
import model.*;
import service.BookingService;

import java.util.Map;

// Implemented by: [Rabia Syed] (Roll No: [26SP-015-CS])
public class AdminMenu {
    private final BookingService service;
    private final ConsoleInput input;
    private final Admin admin;

    public AdminMenu(BookingService service, ConsoleInput input,
                     Admin admin) {
        this.service = service;
        this.input = input;
        this.admin = admin;
    }

    public void run() {
        boolean running = true;
        while (running) {
            System.out.println("\n===== ADMIN MENU =====");
            System.out.println("1. View movies");
            System.out.println("2. Add movie");
            System.out.println("3. Update movie");
            System.out.println("4. Delete movie");
            System.out.println("5. View all bookings");
            System.out.println("6. Sales summary");
            System.out.println("0. Logout");
            int choice = input.readInt("Choose an option: ");

            switch (choice) {
                case 1:
                    ConsoleView.printMovies(service.getMovies());
                    break;
                case 2:
                    addMovie();
                    break;
                case 3:
                    updateMovie();
                    break;
                case 4:
                    deleteMovie();
                    break;
                case 5:
                    ConsoleView.printBookings(service.getAllBookings());
                    break;
                case 6:
                    showSales();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    private void addMovie() {
        String title = input.readLine("Title: ");
        String genre = input.readLine("Genre: ");
        int minutes = input.readInt("Duration (minutes): ");
        double price = input.readDouble("Ticket price: ");
        try {
            Movie m = service.addMovie(title, genre, minutes, price);
            System.out.println("Movie added with ID " + m.getId() + ".");
        } catch (InvalidInputException e) {
            System.out.println("Could not add movie: " + e.getMessage());
        }
    }

    private void updateMovie() {
        ConsoleView.printMovies(service.getMovies());
        int id = input.readInt("\nEnter the ID of the movie to update: ");
        Movie movie = service.findMovie(id);
        if (movie == null) {
            System.out.println("No movie with that ID.");
            return;
        }
        String title = input.readLine("New title [" + movie.getTitle()
                + "] (Enter to keep): ");
        String genre = input.readLine("New genre [" + movie.getGenre()
                + "] (Enter to keep): ");
        int minutes = input.readInt("New duration in minutes: ");
        double price = input.readDouble("New ticket price: ");
        if (title.isEmpty()) title = movie.getTitle();
        if (genre.isEmpty()) genre = movie.getGenre();
        try {
            service.updateMovie(id, title, genre, minutes, price);
            System.out.println("Movie updated.");
        } catch (InvalidInputException e) {
            System.out.println("Could not update movie: " + e.getMessage());
        }
    }

    private void deleteMovie() {
        ConsoleView.printMovies(service.getMovies());
        int id = input.readInt("\nEnter the ID of the movie to delete: ");
        Movie movie = service.findMovie(id);
        if (movie == null) {
            System.out.println("No movie with that ID.");
            return;
        }
        if (input.readYesNo("Delete \"" + movie.getTitle() + "\"? (y/n): ")) {
            service.deleteMovie(id);
            System.out.println("Movie deleted. Old bookings are kept.");
        }
    }

    private void showSales() {
        System.out.println("\n----- SALES SUMMARY -----");
        System.out.println("Total bookings : "
                + service.getAllBookings().size());
        System.out.println("Tickets sold   : " + service.getTotalTickets());
        System.out.printf("Total revenue  : Rs. %.2f%n",
                service.getTotalRevenue());

        Map<String, double[]> sales = service.getSalesByMovie();
        if (!sales.isEmpty()) {
            System.out.println("\nSales by movie:");
            for (Map.Entry<String, double[]> e : sales.entrySet()) {
                System.out.printf("  %-24s %3d tickets   Rs. %.2f%n",
                        e.getKey(), (int) e.getValue()[0], e.getValue()[1]);
            }
        }
    }
}
