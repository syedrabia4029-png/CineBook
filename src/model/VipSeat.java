/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

// Implemented by: [Rabia Syed] (Roll No: [26SP-015-CS])
public class VipSeat extends Seat {

    public VipSeat(char row, int number) {
        super(row, number);
    }

    @Override
    public String getType() {
        return "VIP";
    }

    @Override
    public double calculatePrice(double basePrice) {
        return basePrice * 1.5;
    }
}