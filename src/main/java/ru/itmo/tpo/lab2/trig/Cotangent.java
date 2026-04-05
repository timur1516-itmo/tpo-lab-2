package ru.itmo.tpo.lab2.trig;

import lombok.RequiredArgsConstructor;
import ru.itmo.tpo.lab2.function.AbstractFunction;

import java.math.BigDecimal;

import static java.lang.String.format;

@RequiredArgsConstructor
public class Cotangent extends AbstractFunction {
    private final Sine sine;
    private final Cosine cosine;

    @Override
    public BigDecimal calculate(BigDecimal x, BigDecimal precision) {
        isValid(x, precision);
        BigDecimal expandedPrecision = precision.setScale(precision.scale() + precisionScaleOffset, roundingMode);
        BigDecimal sin = this.sine.calculate(x, expandedPrecision);
        BigDecimal cos = cosine.calculate(x, expandedPrecision);
        if (sin.abs().compareTo(precision) < 0) {
            throw new ArithmeticException(format("У котангенса нет значения при x = %s", x));
        }
        return cos.divide(sin, precision.scale(), roundingMode);
    }
}
