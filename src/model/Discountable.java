package model;

// Implemented by: [Rabia Syed] (Roll No: [26SP-015-CS])
// Interface: every kind of coupon must say how it changes a price.
public interface Discountable {
    String getCode();
    double applyDiscount(double amount);
}
