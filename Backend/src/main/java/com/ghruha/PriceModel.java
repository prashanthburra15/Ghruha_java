package com.ghruha;

import java.util.Map;

/** Least-squares linear regression on two features; replaces pandas + scikit-learn. */
public class PriceModel {

    private static final double[] AREA = {1000, 1200, 1500, 1800, 2000};
    private static final double[] BEDROOMS = {2, 2, 3, 3, 4};
    private static final double[] PRICE = {10000, 12000, 15000, 18000, 22000};

    private static final Map<String, Integer> LOCATION_SCORES = Map.of(
            "Hyderabad", 90, "Warangal", 75, "Delhi", 85, "Bangalore", 95, "Mumbai", 92);

    private final double intercept;
    private final double areaWeight;
    private final double bedroomWeight;

    public PriceModel() {
        double meanA = mean(AREA), meanB = mean(BEDROOMS), meanP = mean(PRICE);
        double aa = 0, bb = 0, ab = 0, ap = 0, bp = 0;
        for (int i = 0; i < AREA.length; i++) {
            double a = AREA[i] - meanA, b = BEDROOMS[i] - meanB, p = PRICE[i] - meanP;
            aa += a * a;
            bb += b * b;
            ab += a * b;
            ap += a * p;
            bp += b * p;
        }
        double det = aa * bb - ab * ab;
        areaWeight = (ap * bb - bp * ab) / det;
        bedroomWeight = (bp * aa - ap * ab) / det;
        intercept = meanP - areaWeight * meanA - bedroomWeight * meanB;
    }

    public int predictPrice(int area, int bedrooms) {
        // The tiny offset stops 11999.999999 being truncated to 11999
        double value = intercept + areaWeight * area + bedroomWeight * bedrooms;
        return (int) (value + Math.copySign(1e-6, value));
    }

    public int predictDemand(int area, int bedrooms, int price, String location) {
        double ratio = (double) price / predictPrice(area, bedrooms);
        int priceScore = ratio < 0.9 ? 90 : ratio <= 1.1 ? 75 : 50;
        int locationScore = LOCATION_SCORES.getOrDefault(location, 70);
        int bedroomScore = bedrooms <= 3 ? 80 : 65;
        return (priceScore + locationScore + bedroomScore) / 3;
    }

    private static double mean(double[] values) {
        double sum = 0;
        for (double v : values) sum += v;
        return sum / values.length;
    }
}
