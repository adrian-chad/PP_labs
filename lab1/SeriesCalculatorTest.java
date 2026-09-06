package org.example;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class SeriesCalculatorTest {

    @Test
    void testPositiveX() {
        double x = 2.0;
        int k = 5;
        double expected = Math.exp(x);
        double delta = 2 * Math.pow(10, -k);

        double actualPrimitive = SeriesCalculator.calculatePrimitive(x, k);
        BigDecimal actualBig = SeriesCalculator.calculateBig(x, k);

        assertEquals(expected, actualPrimitive, delta, "Ошибка в примитивном методе при x = 2");
        assertEquals(expected, actualBig.doubleValue(), delta, "Ошибка в BigDecimal методе при x = 2");
    }

    @Test
    void testNegativeX() {
        double x = -3.0;
        int k = 6;
        double expected = Math.exp(x);
        double delta = Math.pow(10, -k);

        assertEquals(expected, SeriesCalculator.calculatePrimitive(x, k), delta);
        assertEquals(expected, SeriesCalculator.calculateBig(x, k).doubleValue(), delta);
    }

    @Test
    void testZeroX() {
        assertEquals(1.0, SeriesCalculator.calculatePrimitive(0.0, 4), 1e-4);
        assertEquals(1.0, SeriesCalculator.calculateBig(0.0, 4).doubleValue(), 1e-4);
    }

    @Test
    void testMaxXWithoutOverflow() {
        int k = 3;

        int maxIntX = 0;
        for (int x = 1; x <= 1000; x++) {
            double res = SeriesCalculator.calculatePrimitive(x, k);
            if (Double.isInfinite(res) || Double.isNaN(res)) {
                maxIntX = x - 1;
                break;
            }
        }

        double maxDoubleX = maxIntX;
        while (true) {
            double nextX = Math.round((maxDoubleX + 0.01) * 100.0) / 100.0;
            double res = SeriesCalculator.calculatePrimitive(nextX, k);
            if (Double.isInfinite(res) || Double.isNaN(res)) {
                break;
            }
            maxDoubleX = nextX;
        }

        System.out.println("Максимальное целое X без переполнения: " + maxIntX);
        System.out.println("Максимальное дробное X (шаг 0.01) без переполнения: " + maxDoubleX);

        assertFalse(Double.isInfinite(SeriesCalculator.calculatePrimitive(maxDoubleX, k)),
                "При найденном maxDoubleX не должно быть переполнения");
        assertTrue(Double.isInfinite(SeriesCalculator.calculatePrimitive(maxDoubleX + 0.01, k)),
                "При превышении maxDoubleX должно произойти переполнение");
        assertEquals(707, maxIntX, "Максимальное целое X без переполнения должно быть 707");
    }
}
