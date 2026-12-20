package model;

// Implemented by: [Rabia Syed] (Roll No: [26SP-015-CS])
public class FlatCoupon implements Discountable {
    private final String code;
    private final double amountOff;

    public FlatCoupon(String code, double amountOff) { 
        this.code = code; this.amountOff = amountOff; 
    }
    @Override 
    public String getCode() { 
        return code; 
    }
    @Override 
    public double applyDiscount(double amount) { 
        return Math.max(0, amount - amountOff); 
    }
}
