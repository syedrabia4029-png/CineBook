/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import exception.SeatUnavailableException;

// Implemented by: [Rabia Syed] (Roll No: [26SP-015-CS])
// Abstract class: every seat has a row, a number and a booked flag,
// but each seat TYPE calculates its own price.
public abstract class Seat {
    private final char row;
    private final int number;
    private boolean booked;

    public Seat(char row, int number) {
        this.row = row;
        this.number = number;
        this.booked = false;
    }

    public char getRow() { return row; }
    public int getNumber() { return number; }
    public String getLabel() { return "" + row + number; }
    public boolean isBooked() { return booked; }

    // No public setter: a seat can only change state through this method,
    // and it refuses to be booked twice.
    public void book() throws SeatUnavailableException {
        if (booked) {
            throw new SeatUnavailableException(getLabel());
        }
        booked = true;
    }

    public abstract String getType();
    public abstract double calculatePrice(double basePrice);
}
