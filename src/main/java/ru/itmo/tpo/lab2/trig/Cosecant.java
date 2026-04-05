package ru.itmo.tpo.lab2.trig;

import lombok.RequiredArgsConstructor;
import ru.itmo.tpo.lab2.function.AbstractFunction;

import java.math.BigDecimal;

import static java.lang.String.format;

@RequiredArgsConstructor
public class Cosecant extends AbstractFunction {
    private final Sine sine;

    @Override
    public BigDecimal calculate(BigDecimal x, BigDecimal precision) {
        isValid(x, precision);
        BigDecimal sin = this.sine.calculate(x, precision.setScale(precision.scale() + precisionScaleOffset, roundingMode));
        if (sin.abs().compareTo(precision) < 0) {
            throw new ArithmeticException(format("У косеканса нет значения при x = %s", x));
        }
        return BigDecimal.ONE.divide(sin, precision.scale(), roundingMode);
    }
}
