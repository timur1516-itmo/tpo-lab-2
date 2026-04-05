package ru.itmo.tpo.lab2.trig;

import lombok.RequiredArgsConstructor;
import ru.itmo.tpo.lab2.function.AbstractFunction;

import java.math.BigDecimal;

import static java.lang.String.format;

@RequiredArgsConstructor
public class Secant extends AbstractFunction {
    private final Cosine cosine;

    @Override
    public BigDecimal calculate(BigDecimal x, BigDecimal precision) {
        isValid(x, precision);
        BigDecimal cos = cosine.calculate(x, precision.setScale(precision.scale() + precisionScaleOffset, roundingMode));
        if (cos.abs().compareTo(precision) < 0) {
            throw new ArithmeticException(format("У секанса нет значения при x = %s", x));
        }
        return BigDecimal.ONE.divide(cos, precision.scale(), roundingMode);
    }
}
