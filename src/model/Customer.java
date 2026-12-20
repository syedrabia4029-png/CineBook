/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

// Implemented by: [Rabia Syed] (Roll No: [26SP-015-CS])
public class Customer extends User {

    public Customer(String username, String password, String fullName) {
        super(username, password, fullName);
    }

    @Override
    public String getRole() {
        return "Customer";
    }

    @Override
    public String getWelcomeMessage() {
        return "Welcome, " + getFullName() + "! Pick a movie to book.";
    }
}
