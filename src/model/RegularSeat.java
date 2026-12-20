/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

// Implemented by: [Rabia Syed] (Roll No: [26SP-015-CS])
public class RegularSeat extends Seat {

    public RegularSeat(char row, int number) {
        super(row, number);
    }

    @Override
    public String getType() {
        return "Regular";
    }

    @Override
    public double calculatePrice(double basePrice) {
        return basePrice;
    }
}
