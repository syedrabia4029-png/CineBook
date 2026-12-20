/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package console;

import model.Booking;
import model.Movie;
import model.Seat;
import model.Showtime;

import java.util.List;

// Implemented by: [Qayoom Shaikh] (Roll No: [26SP-034-CS])
// Static helper methods that print tables and the seat map.
public class ConsoleView {

    public static void printMovies(List<Movie> movies) {
        if (movies.isEmpty()) {
            System.out.println("No movies available.");
            return;
        }
        System.out.printf("%-4s %-24s %-12s %-8s %-9s%n",
                "ID", "Title", "Genre", "Minutes", "Price");
        System.out.println("-".repeat(61));
        for (Movie m : movies) {
            System.out.printf("%-4d %-24s %-12s %-8d %-9.2f%n", m.getId(),
                    m.getTitle(), m.getGenre(), m.getDurationMinutes(),
                    m.getTicketPrice());
        }
    }

    public static void printBookings(List<Booking> bookings) {
        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }
        System.out.printf("%-8s %-10s %-18s %-9s %-12s %-10s%n", "ID",
                "Customer", "Movie", "Time", "Seats", "Total");
        System.out.println("-".repeat(72));
        for (Booking b : bookings) {
            System.out.printf("%-8s %-10s %-18s %-9s %-12s %-10.2f%n",
                    b.getBookingId(), b.getUsername(), b.getMovieTitle(),
                    b.getShowTime(), b.getSeats(), b.getTotalPrice());
        }
    }

    public static void printSeatMap(Showtime showtime, Movie movie) {
        System.out.println("\n" + showtime.getHall().getName() + " | "
                + movie.getTitle() + " | " + showtime.getTime());
        System.out.println("\n        ----------- SCREEN -----------\n");
        for (int r = 0; r < showtime.getRows(); r++) {
            for (int c = 0; c < showtime.getColumns(); c++) {
                Seat seat = showtime.getSeat(r, c);
                // [XX] means booked, otherwise show the seat label
                String cell = seat.isBooked() ? "XX" : seat.getLabel();
                System.out.printf("[%-2s] ", cell);
            }
            System.out.println();
        }
        double base = movie.getTicketPrice();
        Seat first = showtime.getSeat(0, 0);
        Seat last = showtime.getSeat(showtime.getRows() - 1, 0);
        System.out.println("\n[XX] = booked");
        System.out.println(first.getType() + " seats (row "
                + first.getRow() + "): Rs. " + first.calculatePrice(base));
        System.out.println(last.getType() + " seats (row "
                + last.getRow() + "): Rs. " + last.calculatePrice(base));
        System.out.println("Seats available: " + showtime.countAvailable());
    }
}
