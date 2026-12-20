/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package exception;

// Implemented by: [Taha Shamsi] (Roll No: [26SP-056-CS])

// A CHECKED exception: the compiler forces the caller to handle it
// (try/catch) or to declare it with "throws".
// It is thrown when a seat does not exist or is already booked.

public class SeatUnavailableException extends Exception {
    private static final long serialVersionUID = 1L;

    private final String seatLabel;

    public SeatUnavailableException(String seatLabel) {
        super("Seat " + seatLabel + " is not available.");
        this.seatLabel = seatLabel;
    }

    public String getSeatLabel() {
        return seatLabel;
    }
}

