package ru.itmo.tpo.lab2;

import lombok.RequiredArgsConstructor;
import ru.itmo.tpo.lab2.function.AbstractFunction;
import ru.itmo.tpo.lab2.log.BaseNLogarithm;
import ru.itmo.tpo.lab2.log.NaturalLogarithm;
import ru.itmo.tpo.lab2.trig.*;

import java.math.BigDecimal;

import static java.lang.String.format;
import static java.math.BigDecimal.ZERO;

@RequiredArgsConstructor
public class EquationSystem extends AbstractFunction {
    private final Sine sine;
    private final Secant sec;
    private final Cosecant csc;
    private final Cotangent cot;
    private final NaturalLogarithm ln;
    private final BaseNLogarithm log2;
    private final BaseNLogarithm log3;

    @Override
    public BigDecimal calculate(BigDecimal x, BigDecimal precision) {
        isValid(x, precision);
        BigDecimal p = precision.setScale(precision.scale() + precisionScaleOffset, roundingMode);
        BigDecimal singularityThreshold = BigDecimal.valueOf(Math.sqrt(precision.doubleValue()));

        try {
            if (x.compareTo(ZERO) <= 0) {
                BigDecimal cscValue = csc.calculate(x, p);
                BigDecimal secValue = sec.calculate(x, p);
                BigDecimal sinValue = sine.calculate(x, p);
                BigDecimal cotValue = cot.calculate(x, p);

                BigDecimal ratio = cscValue.divide(secValue, precision.scale() + precisionScaleOffset, roundingMode);
                BigDecimal numerator = ratio.multiply(sinValue);
                BigDecimal denominator = secValue.add(cotValue);
                if (denominator.abs().compareTo(singularityThreshold) < 0) {
                    throw new ArithmeticException(format("У функции нет значения при x = %s", x));
                }
                BigDecimal sum = numerator
                        .divide(denominator, precision.scale() + precisionScaleOffset, roundingMode)
                        .add(sinValue.pow(3));
                return sum.pow(2).setScale(precision.scale(), roundingMode);
            }

            BigDecimal lnValue = ln.calculate(x, p);
            BigDecimal log3Value = log3.calculate(x, p);
            BigDecimal log2Value = log2.calculate(x, p);

            BigDecimal left = lnValue.multiply(lnValue)
                    .divide(lnValue, precision.scale() + precisionScaleOffset, roundingMode)
                    .add(log3Value);
            BigDecimal middle = log3Value.add(log2Value);
            BigDecimal right = lnValue.pow(3).add(log3Value);
            return left
                    .add(middle)
                    .add(right)
                    .setScale(precision.scale(), roundingMode);
        } catch (ArithmeticException exception) {
            throw new ArithmeticException(format("У функции нет значения при x = %s", x));
        }
    }
}
