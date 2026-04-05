package ru.itmo.tpo.lab2.log;

import ru.itmo.tpo.lab2.function.AbstractFunction;

import java.math.BigDecimal;
import java.math.MathContext;

import static java.lang.String.format;
import static java.math.BigDecimal.ONE;
import static java.math.BigDecimal.ZERO;

public class NaturalLogarithm extends AbstractFunction {
    public NaturalLogarithm() {
        super();
    }

    @Override
    public BigDecimal calculate(BigDecimal x, BigDecimal precision) throws ArithmeticException {
        isValid(x, precision);
        if (x.compareTo(ZERO) <= 0) {
            throw new ArithmeticException(format("Натуральный логарифм не имеет значения при x = %s", x));
        }
        if (x.compareTo(ONE) == 0) {
            return ZERO.setScale(precision.scale(), roundingMode);
        }
        int scale = precision.scale() + precisionScaleOffset;
        BigDecimal z = x.subtract(BigDecimal.ONE).divide(x.add(BigDecimal.ONE), scale, roundingMode);
        BigDecimal z2 = z.pow(2);
        BigDecimal result = ZERO;
        BigDecimal term = z;
        int i = 1;
        do {
            result = result.add(term.divide(BigDecimal.valueOf(i), scale, roundingMode));
            term = term.multiply(z2);
            i += 2;
        } while (term.abs().compareTo(precision) > 0 && i < getSeriesLength());

        return result.multiply(BigDecimal.valueOf(2)).setScale(precision.scale(), roundingMode);
    }
}
