/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import exception.InvalidInputException;

// Implemented by: [Rabia Syed] (Roll No: [26SP-015-CS])
public final class Movie {
    private final int id;          // an id never changes, so no setter
    private String title;
    private String genre;
    private int durationMinutes;
    private double ticketPrice;

    public Movie(int id, String title, String genre,
                 int durationMinutes, double ticketPrice) {
        this.id = id;
        // the setters check the values, so a Movie can never be invalid
        setTitle(title);
        setGenre(genre);
        setDurationMinutes(durationMinutes);
        setTicketPrice(ticketPrice);
    }
    // Overloaded constructor: same name, fewer parameters.
    // It calls the full constructor with default duration and price.
    public Movie(int id, String title, String genre) {
    this(id, title, genre, 120, 1000);
    }
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public int getDurationMinutes() { return durationMinutes; }
    public double getTicketPrice() { return ticketPrice; }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new InvalidInputException("Title cannot be empty.");
        }
        this.title = title.trim();
    }

    public void setGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            throw new InvalidInputException("Genre cannot be empty.");
        }
        this.genre = genre.trim();
    }

    public void setDurationMinutes(int minutes) {
        if (minutes < 1 || minutes > 600) {
            throw new InvalidInputException(
                    "Duration must be between 1 and 600 minutes.");
        }
        this.durationMinutes = minutes;
    }

    public void setTicketPrice(double price) {
        if (price <= 0) {
            throw new InvalidInputException(
                    "Ticket price must be greater than 0.");
        }
        this.ticketPrice = price;
    }

    // One line of text for saving in data/movies.txt
    public String toFileString() {
        return id + "|" + title + "|" + genre + "|"
                + durationMinutes + "|" + ticketPrice;
    }

    @Override
    public String toString() {
        return id + " | " + title + " | " + genre + " | "
                + durationMinutes + " min | Rs. " + ticketPrice;
    }
}
