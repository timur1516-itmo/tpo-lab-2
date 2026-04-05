package ru.itmo.tpo.lab2.function;

import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Getter
public abstract class AbstractFunction {
    private static final int MAX_ITERATIONS = 10_000;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_EVEN;
    private static final int PRECISION_SCALE_OFFSET = 12;

    protected final int seriesLength = MAX_ITERATIONS;
    protected final int precisionScaleOffset = PRECISION_SCALE_OFFSET;
    protected final RoundingMode roundingMode = ROUNDING_MODE;

    protected void isValid(BigDecimal x, BigDecimal precision) {
        Objects.requireNonNull(x, "Аргумент не должен быть null");
        Objects.requireNonNull(precision, "Точность не должна быть null");
        if (precision.compareTo(BigDecimal.ZERO) <= 0 || precision.compareTo(BigDecimal.ONE) >= 0) {
            throw new ArithmeticException("Значение точности должно быть между 0 и 1");
        }
    }

    public abstract BigDecimal calculate(BigDecimal x, BigDecimal precision);
}
