/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

// Implemented by: [Zohaib Hassan Memon] (Roll No: [26SP-051-CS])
public class Showtime {
    private final int movieId;
    private final String time;
    private final Hall hall;
    private final Seat[][] seats;

    public Showtime(int movieId, String time, Hall hall) {
        this.movieId = movieId;
        this.time = time;
        this.hall = hall;
        this.seats = new Seat[hall.getRows()][hall.getColumns()];
        // The first rows of the hall are VIP, the others are Regular.
        // The array type is Seat, but it holds child objects (polymorphism).
        for (int r = 0; r < hall.getRows(); r++) {
            char rowLetter = (char) ('A' + r);
            for (int c = 0; c < hall.getColumns(); c++) {
                if (r < hall.getVipRows()) {
                    seats[r][c] = new VipSeat(rowLetter, c + 1);
                } else {
                    seats[r][c] = new RegularSeat(rowLetter, c + 1);
                }
            }
        }
    }

    public int getMovieId() { return movieId; }
    public String getTime() { return time; }
    public Hall getHall() { return hall; }
    public int getRows() { return hall.getRows(); }
    public int getColumns() { return hall.getColumns(); }
    public Seat getSeat(int row, int col) { return seats[row][col]; }

    public Seat findSeat(String label) {
    for (int r = 0; r < seats.length; r++) {
        for (int c = 0; c < seats[r].length; c++) {

            if (seats[r][c].getLabel().equals(label)) {
                return seats[r][c];
            }
        }
    }
    return null;
}

    public int countAvailable() {
    int count = 0;
    for (int r = 0; r < seats.length; r++) {
        for (int c = 0; c < seats[r].length; c++) {

            if (!seats[r][c].isBooked()) {
                count++;
            }
        }
    }
    return count;
    }
}