/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package exception;

// Implemented by: [Taha Shamsi] (Roll No: [26SP-056-CS])

// An UNCHECKED exception (extends RuntimeException): used when data typed
// by the user is not acceptable, for example a negative ticket price.

public class InvalidInputException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public InvalidInputException(String message) {
        super(message);
    }
}
