package org.example;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;

public class SeriesCalculator {

    public static double calculatePrimitive(double x, int k) {
        double epsilon = Math.pow(10, -k);
        double sum = 0.0;
        double term = 1.0;
        int n = 1;

        while (Math.abs(term) >= epsilon && !Double.isInfinite(sum)) {
            sum += term;
            term = term * x / n;
            n++;
        }
        return sum;
    }

    public static BigDecimal calculateBig(double xVal, int kVal) {
        BigDecimal x = BigDecimal.valueOf(xVal);
        BigInteger kBig = BigInteger.valueOf(kVal);

        int scale = kBig.intValue() + 15;
        MathContext mc = new MathContext(scale, RoundingMode.HALF_UP);

        BigDecimal epsilon = BigDecimal.ONE.divide(BigDecimal.TEN.pow(kBig.intValue()), mc);

        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal term = BigDecimal.ONE;
        BigInteger n = BigInteger.ONE;

        while (term.abs().compareTo(epsilon) >= 0) {
            sum = sum.add(term, mc);

            BigDecimal nDec = new BigDecimal(n);
            term = term.multiply(x, mc).divide(nDec, mc);
            n = n.add(BigInteger.ONE);
        }

        double tempDouble = sum.doubleValue();
        return BigDecimal.valueOf(tempDouble).setScale(kVal + 1, RoundingMode.HALF_UP);
    }
}
