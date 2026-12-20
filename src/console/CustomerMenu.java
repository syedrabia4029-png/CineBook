/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package console;

import exception.SeatUnavailableException;
import model.*;
import service.BookingService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Implemented by: [Adina Aslam] (Roll No: [26SP-022-CS])
public class CustomerMenu {
    private final BookingService service;
    private final ConsoleInput input;
    private final Customer customer;

    public CustomerMenu(BookingService service, ConsoleInput input,
                        Customer customer) {
        this.service = service;
        this.input = input;
        this.customer = customer;
    }

    public void run() {
        boolean running = true;
        while (running) {
            System.out.println("\n===== CUSTOMER MENU =====");
            System.out.println("1. View movies");
            System.out.println("2. Book tickets");
            System.out.println("3. My bookings");
            System.out.println("0. Logout");
            int choice = input.readInt("Choose an option: ");

            switch (choice) {
                case 1:
                    ConsoleView.printMovies(service.getMovies());
                    break;
                case 2:
                    bookTickets();
                    break;
                case 3:
                    showMyBookings();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    private void bookTickets() {
        List<Movie> movies = service.getMovies();
        ConsoleView.printMovies(movies);
        if (movies.isEmpty()) return;

        int movieId = input.readInt("\nEnter movie ID (0 to cancel): ");
        if (movieId == 0) return;
        Movie movie = service.findMovie(movieId);
        if (movie == null) {
            System.out.println("No movie with that ID.");
            return;
        }

        String[] slots = BookingService.TIME_SLOTS;
        System.out.println("\nShowtimes for " + movie.getTitle() + ":");
        for (int i = 0; i < slots.length; i++) {
            System.out.println((i + 1) + ". " + slots[i]);
        }
        int slot = input.readInt("Choose a showtime: ");
        if (slot < 1 || slot > slots.length) {
            System.out.println("Invalid showtime.");
            return;
        }
        Showtime showtime = service.getShowtime(movieId, slots[slot - 1]);

        ConsoleView.printSeatMap(showtime, movie);
        String line = input.readLine(
                "\nEnter seats separated by spaces (e.g. A1 A2) or 0: ");
        if (line.isEmpty() || line.equals("0")) return;

        List<String> labels = new ArrayList<>(
                Arrays.asList(line.toUpperCase().split("\\s+")));
        for (String label : labels) {
            if (showtime.findSeat(label) == null) {
                System.out.println("Seat " + label + " does not exist.");
                return;
            }
        }

        double total = service.calculateTotal(movie, showtime, labels);
        System.out.println("Seats: " + String.join(", ", labels));
        System.out.printf("Total price: Rs. %.2f%n", total);
        if (!input.readYesNo("Confirm booking? (y/n): ")) {
            System.out.println("Booking cancelled.");
            return;
        }

        try {
            Booking booking = service.bookSeats(customer, movie, showtime,
                    labels);
            System.out.println("\nBooking successful!\n");
            System.out.println(booking.toTicketText());
        } catch (SeatUnavailableException e) {
            System.out.println("Booking failed: " + e.getMessage());
        }
    }

    private void showMyBookings() {
        List<Booking> list = service.getBookingsFor(customer.getUsername());
        ConsoleView.printBookings(list);
        if (list.isEmpty()) return;

        String id = input.readLine(
                "\nEnter a booking ID to view its ticket (0 to go back): ");
        for (Booking b : list) {
            if (b.getBookingId().equalsIgnoreCase(id)) {
                System.out.println(b.toTicketText());
                return;
            }
        }
        if (!id.equals("0") && !id.isEmpty()) {
            System.out.println("No booking with that ID.");
        }
    }
}
