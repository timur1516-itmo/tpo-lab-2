package ru.itmo.tpo.lab2.trig.module;

import net.jqwik.api.ForAll;
import net.jqwik.api.Label;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.DoubleRange;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.itmo.tpo.lab2.trig.Sine;

import java.math.BigDecimal;

import static ru.itmo.tpo.lab2.TestSupport.PRECISION;
import static ru.itmo.tpo.lab2.TestSupport.TWO_PI;
import static ru.itmo.tpo.lab2.TestSupport.assertClose;
import static ru.itmo.tpo.lab2.TestSupport.expected;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SineTest {
    private final Sine sine = new Sine();

    @Test
    void shouldRejectNullArgument() {
        assertThrows(NullPointerException.class, () -> sine.calculate(null, PRECISION));
        assertThrows(NullPointerException.class, () -> sine.calculate(BigDecimal.ONE, null));
    }

    @Test
    void shouldRejectInvalidPrecisionValue() {
        assertThrows(ArithmeticException.class, () -> sine.calculate(BigDecimal.ONE, BigDecimal.ZERO));
        assertThrows(ArithmeticException.class, () -> sine.calculate(BigDecimal.ONE, BigDecimal.valueOf(-0.1)));
        assertThrows(ArithmeticException.class, () -> sine.calculate(BigDecimal.ONE, BigDecimal.ONE));
    }

    @ParameterizedTest(name = "sin({0}) = {1}")
    @DisplayName("Проверка табличных значений sin(x)")
    @CsvSource({
            "-3.1415926536, 0.0000000000",
            "-2.3561944902, -0.7071067812",
            "-1.5707963268, -1.0000000000",
            "-0.7853981634, -0.7071067812",
            "0.0000000000, 0.0000000000",
            "0.7853981634, 0.7071067812",
            "1.5707963268, 1.0000000000",
            "2.3561944902, 0.7071067812",
            "3.1415926536, 0.0000000000"
    })
    void shouldCalculateTableValues(BigDecimal x, BigDecimal y) {
        assertClose(expected(y.toPlainString()), sine.calculate(x, PRECISION));
    }

    @Property
    @Label("sin(x) = -sin(-x)")
    void shouldBeOdd(@ForAll @DoubleRange(min = -10.0, max = 10.0) double x) {
        BigDecimal input = BigDecimal.valueOf(x);
        BigDecimal positive = sine.calculate(input, PRECISION);
        BigDecimal negative = sine.calculate(input.negate(), PRECISION).negate();

        assertClose(positive, negative);
    }

    @Property
    @Label("sin(x) = sin(x + 2pi)")
    void shouldBePeriodic(@ForAll @DoubleRange(min = -10.0, max = 10.0) double x) {
        BigDecimal input = BigDecimal.valueOf(x);
        BigDecimal actual = sine.calculate(input, PRECISION);
        BigDecimal periodic = sine.calculate(input.add(TWO_PI), PRECISION);

        assertClose(actual, periodic);
    }
}
