package com.canteengo.util;

import java.util.ArrayList;
import java.util.List;

public class CouponManager {

    public static final int TYPE_PERCENT = 1;
    public static final int TYPE_FIXED   = 2;

    public static class Coupon {
        public String code;
        public int    type;
        public double value;
        public double minOrder;
        public String description;

        public Coupon(String code, int type, double value,
                      double minOrder, String description) {
            this.code        = code;
            this.type        = type;
            this.value       = value;
            this.minOrder    = minOrder;
            this.description = description;
        }
    }

    private static final List<Coupon> COUPONS = new ArrayList<>();
    static {
        COUPONS.add(new Coupon("WELCOME10", TYPE_PERCENT, 10, 0,   "10% off your order"));
        COUPONS.add(new Coupon("SAVE20",    TYPE_PERCENT, 20, 100, "20% off on orders above ₹100"));
        COUPONS.add(new Coupon("FLAT50",    TYPE_FIXED,   50, 150, "₹50 off on orders above ₹150"));
        COUPONS.add(new Coupon("CANTEEN5",  TYPE_FIXED,    5, 0,   "₹5 off — always!"));
    }

    public static List<Coupon> getAllCoupons() {
        return COUPONS;
    }

    public static Coupon validate(String code) {
        if (code == null) return null;
        String trimmed = code.trim().toUpperCase();
        for (Coupon c : COUPONS) {
            if (c.code.equals(trimmed)) return c;
        }
        return null;
    }

    public static double getDiscount(Coupon coupon, double cartTotal) {
        if (coupon == null || cartTotal < coupon.minOrder) return 0;
        if (coupon.type == TYPE_PERCENT)
            return cartTotal * (coupon.value / 100.0);
        return coupon.value;
    }
}