package model;

// Implemented by: [Rabia Syed] (Roll No: [26SP-015-CS])
public class PercentCoupon implements Discountable {
    private final String code;
    private final double percent;

    public PercentCoupon(String code, double percent) { this.code = code; this.percent = percent; }
    @Override public String getCode() { return code; }
    @Override public double applyDiscount(double amount) { return amount - amount * percent / 100; }
}
