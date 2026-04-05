package ru.itmo.tpo.lab2.log;

import lombok.RequiredArgsConstructor;
import ru.itmo.tpo.lab2.function.AbstractFunction;

import java.math.BigDecimal;

import static java.lang.String.format;

@RequiredArgsConstructor
public class BaseNLogarithm extends AbstractFunction {
    private final int base;
    private final NaturalLogarithm naturalLogarithm;

    @Override
    public BigDecimal calculate(BigDecimal x, BigDecimal precision) {
        isValid(x, precision);
        if (x.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ArithmeticException(format("Логарифм с основанием %s не имеет значения при x = %s", base, x));
        }
        BigDecimal internalPrecision = precision.setScale(precision.scale() + precisionScaleOffset, roundingMode);
        BigDecimal numerator = naturalLogarithm.calculate(x, internalPrecision);
        BigDecimal denominator = naturalLogarithm.calculate(BigDecimal.valueOf(base), internalPrecision);
        return numerator.divide(denominator, precision.scale(), roundingMode);
    }
}
