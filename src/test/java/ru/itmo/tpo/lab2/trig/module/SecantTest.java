package ru.itmo.tpo.lab2.trig.module;

import net.jqwik.api.Assume;
import net.jqwik.api.ForAll;
import net.jqwik.api.Label;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.DoubleRange;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.itmo.tpo.lab2.trig.Cosine;
import ru.itmo.tpo.lab2.trig.Secant;
import ru.itmo.tpo.lab2.trig.Sine;

import java.math.BigDecimal;

import static ru.itmo.tpo.lab2.TestSupport.PRECISION;
import static ru.itmo.tpo.lab2.TestSupport.TWO_PI;
import static ru.itmo.tpo.lab2.TestSupport.assertClose;
import static ru.itmo.tpo.lab2.TestSupport.expected;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SecantTest {
    private static final BigDecimal PROPERTY_TOLERANCE = new BigDecimal("0.0000010");
    private final Secant secant = new Secant(new Cosine(new Sine()));

    @Test
    void shouldRejectNullArgument() {
        assertThrows(NullPointerException.class, () -> secant.calculate(null, PRECISION));
        assertThrows(NullPointerException.class, () -> secant.calculate(BigDecimal.ONE, null));
    }

    @Test
    void shouldRejectInvalidPrecisionValue() {
        assertThrows(ArithmeticException.class, () -> secant.calculate(BigDecimal.ONE, BigDecimal.ZERO));
        assertThrows(ArithmeticException.class, () -> secant.calculate(BigDecimal.ONE, BigDecimal.valueOf(-0.1)));
        assertThrows(ArithmeticException.class, () -> secant.calculate(BigDecimal.ONE, BigDecimal.ONE));
    }

    @ParameterizedTest(name = "sec({0}) = {1}")
    @DisplayName("Проверка значений sec(x)")
    @CsvSource({
            "-3.1415926536, -1.0000000000",
            "-2.3561944902, -1.4142135624",
            "-1.5707963268, NaN",
            "-0.7853981634, 1.4142135624",
            "0.0000000000, 1.0000000000",
            "0.7853981634, 1.4142135624",
            "1.5707963268, NaN",
            "2.3561944902, -1.4142135624",
            "3.1415926536, -1.0000000000"
    })
    void shouldCalculateTableValues(BigDecimal x, String y) {
        if ("NaN".equals(y)) {
            assertThrows(ArithmeticException.class, () -> secant.calculate(x, PRECISION));
            return;
        }

        assertClose(expected(y), secant.calculate(x, PRECISION));
    }

    @Property
    @Label("sec(x) = sec(-x)")
    void shouldBeEven(@ForAll @DoubleRange(min = -10.0, max = 10.0) double x) {
        Assume.that(Math.abs(Math.cos(x)) > 5.0e-3);
        BigDecimal input = BigDecimal.valueOf(x);

        try {
            BigDecimal actual = secant.calculate(input, PRECISION);
            BigDecimal mirrored = secant.calculate(input.negate(), PRECISION);
            assertClose(actual, mirrored, PROPERTY_TOLERANCE);
        } catch (ArithmeticException exception) {
            Assume.that(false);
        }
    }

    @Property
    @Label("sec(x) = sec(x + 2pi)")
    void shouldBePeriodic(@ForAll @DoubleRange(min = -10.0, max = 10.0) double x) {
        Assume.that(Math.abs(Math.cos(x)) > 5.0e-3);
        BigDecimal input = BigDecimal.valueOf(x);

        try {
            BigDecimal actual = secant.calculate(input, PRECISION);
            BigDecimal periodic = secant.calculate(input.add(TWO_PI), PRECISION);
            assertClose(actual, periodic, PROPERTY_TOLERANCE);
        } catch (ArithmeticException exception) {
            Assume.that(false);
        }
    }
}
