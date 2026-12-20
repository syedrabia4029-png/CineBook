/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

// Implemented by: [Rabia Syed] (Roll No: [26SP-15-CS])
// Abstract parent class for everyone who can log in.
public abstract class User {
    private final String username;
    private final String password;
    private final String fullName;

    public User(String username, String password, String fullName) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
    }

    public String getUsername() { return username; }
    public String getFullName() { return fullName; }

    public boolean checkPassword(String input) {
        return password.equals(input);
    }

    // Each child class answers these in its own way (polymorphism)
    public abstract String getRole();
    public abstract String getWelcomeMessage();

    public String toFileString() {
        return getRole() + "|" + username + "|" + password
                + "|" + fullName;
    }
}
