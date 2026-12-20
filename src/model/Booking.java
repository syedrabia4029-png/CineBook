/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Implemented by: [Rabia Syed] (Roll No: [26SP-015-CS])
public class Booking {
    private final String bookingId;
    private final String username;
    private final int movieId;
    private final String movieTitle;
    private final String showTime;
    private final String seats;      // example: "A1,A2"
    private final double totalPrice;
    private final String bookedAt;

    public Booking(String bookingId, String username, int movieId,
                   String movieTitle, String showTime, String seats,
                   double totalPrice, String bookedAt) {
        this.bookingId = bookingId;
        this.username = username;
        this.movieId = movieId;
        this.movieTitle = movieTitle;
        this.showTime = showTime;
        this.seats = seats;
        this.totalPrice = totalPrice;
        this.bookedAt = bookedAt;
    }

    public String getBookingId() { return bookingId; }
    public String getUsername() { return username; }
    public int getMovieId() { return movieId; }
    public String getMovieTitle() { return movieTitle; }
    public String getShowTime() { return showTime; }
    public String getSeats() { return seats; }
    public double getTotalPrice() { return totalPrice; }
    public String getBookedAt() { return bookedAt; }

    public int getSeatCount() {
        return seats.isEmpty() ? 0 : seats.split(",").length;
    }

    public static String now() {
        return LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    public String toFileString() {
        return String.join("|", bookingId, username,
                String.valueOf(movieId), movieTitle, showTime, seats,
                String.valueOf(totalPrice), bookedAt);
    }

    public static Booking fromFileString(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 8) return null;
        return new Booking(p[0], p[1], Integer.parseInt(p[2]), p[3],
                p[4], p[5], Double.parseDouble(p[6]), p[7]);
    }

    public String toTicketText() {
        String line = "==================================\n";
        return line
            + "         CINEBOOK CINEMA TICKET\n"
            + line
            + String.format("Booking ID : %s%n", bookingId)
            + String.format("Customer   : %s%n", username)
            + String.format("Movie      : %s%n", movieTitle)
            + String.format("Show Time  : %s%n", showTime)
            + String.format("Seats      : %s%n", seats.replace(",", ", "))
            + String.format("Tickets    : %d%n", getSeatCount())
            + String.format("Total      : Rs. %.2f%n", totalPrice)
            + String.format("Booked At  : %s%n", bookedAt)
            + line
            + "      Enjoy your movie!\n";
    }
}
