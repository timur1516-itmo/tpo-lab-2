package ru.itmo.tpo.lab2;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.assertTrue;

public final class TestSupport {
    public static final BigDecimal PRECISION = new BigDecimal("0.0000001");
    public static final BigDecimal PI = BigDecimal.valueOf(Math.PI);
    public static final BigDecimal TWO_PI = BigDecimal.valueOf(2 * Math.PI);

    private TestSupport() {
    }

    public static BigDecimal expected(String value) {
        return new BigDecimal(value).setScale(PRECISION.scale(), RoundingMode.HALF_EVEN);
    }

    public static void assertClose(BigDecimal expected, BigDecimal actual) {
        assertClose(expected, actual, PRECISION);
    }

    public static void assertClose(BigDecimal expected, BigDecimal actual, BigDecimal tolerance) {
        BigDecimal difference = expected.subtract(actual).abs();
        assertTrue(
                difference.compareTo(tolerance) <= 0,
                () -> "Ожидалось значение в пределах " + tolerance + ": expected=" + expected + ", actual=" + actual
        );
    }
}
