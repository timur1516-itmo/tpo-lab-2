package ru.itmo.tpo.lab2.trig;

import lombok.RequiredArgsConstructor;
import ru.itmo.tpo.lab2.function.AbstractFunction;

import java.math.BigDecimal;

@RequiredArgsConstructor
public class Cosine extends AbstractFunction {
    private final Sine sine;

    @Override
    public BigDecimal calculate(BigDecimal x, BigDecimal precision) {
        isValid(x, precision);
        BigDecimal piHalf = BigDecimal.valueOf(Math.PI).divide(BigDecimal.valueOf(2), precision.scale() + precisionScaleOffset, roundingMode);
        return sine.calculate(piHalf.subtract(x), precision);
    }
}
