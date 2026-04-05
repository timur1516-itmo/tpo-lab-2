package ru.itmo.tpo.lab2.trig;

import ru.itmo.tpo.lab2.function.AbstractFunction;

import java.math.BigDecimal;

public class Sine extends AbstractFunction {
    private static final BigDecimal TWO_PI = BigDecimal.valueOf(Math.PI * 2.0);

    @Override
    public BigDecimal calculate(BigDecimal x, BigDecimal precision) {
        isValid(x, precision);

        int scale = precision.scale() + precisionScaleOffset;
        BigDecimal reducedX = reduceArgument(x);
        BigDecimal result = reducedX;
        BigDecimal term = reducedX;
        BigDecimal xSquared = reducedX.multiply(reducedX);

        int i = 1;
        do {
            term = term.multiply(xSquared)
                    .divide(BigDecimal.valueOf((2L * i) * (2L * i + 1)), scale, roundingMode);
            result = i % 2 == 1
                    ? result.subtract(term)
                    : result.add(term);
            i++;
        } while (term.abs().compareTo(precision.divide(BigDecimal.TEN, scale, roundingMode)) > 0);

        return result.setScale(precision.scale(), roundingMode);
    }

    private BigDecimal reduceArgument(BigDecimal x) {
        BigDecimal pi = BigDecimal.valueOf(Math.PI);
        BigDecimal reduced = x.remainder(TWO_PI);
        if (reduced.compareTo(pi) > 0) {
            reduced = reduced.subtract(TWO_PI);
        } else if (reduced.compareTo(pi.negate()) < 0) {
            reduced = reduced.add(TWO_PI);
        }
        return reduced;
    }
}
