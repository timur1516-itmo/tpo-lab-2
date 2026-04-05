package ru.itmo.tpo.lab2.trig.module;

import net.jqwik.api.ForAll;
import net.jqwik.api.Label;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.DoubleRange;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.itmo.tpo.lab2.trig.Cosine;
import ru.itmo.tpo.lab2.trig.Sine;

import java.math.BigDecimal;

import static ru.itmo.tpo.lab2.TestSupport.PRECISION;
import static ru.itmo.tpo.lab2.TestSupport.TWO_PI;
import static ru.itmo.tpo.lab2.TestSupport.assertClose;
import static ru.itmo.tpo.lab2.TestSupport.expected;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CosineTest {
    private final Cosine cosine = new Cosine(new Sine());

    @Test
    void shouldRejectNullArgument() {
        assertThrows(NullPointerException.class, () -> cosine.calculate(null, PRECISION));
        assertThrows(NullPointerException.class, () -> cosine.calculate(BigDecimal.ONE, null));
    }

    @Test
    void shouldRejectInvalidPrecisionValue() {
        assertThrows(ArithmeticException.class, () -> cosine.calculate(BigDecimal.ONE, BigDecimal.ZERO));
        assertThrows(ArithmeticException.class, () -> cosine.calculate(BigDecimal.ONE, BigDecimal.valueOf(-0.1)));
        assertThrows(ArithmeticException.class, () -> cosine.calculate(BigDecimal.ONE, BigDecimal.ONE));
    }

    @ParameterizedTest(name = "cos({0}) = {1}")
    @DisplayName("Проверка табличных значений cos(x)")
    @CsvSource({
            "-3.1415926536, -1.0000000000",
            "-2.3561944902, -0.7071067812",
            "-1.5707963268, 0.0000000000",
            "-0.7853981634, 0.7071067812",
            "0.0000000000, 1.0000000000",
            "0.7853981634, 0.7071067812",
            "1.5707963268, 0.0000000000",
            "2.3561944902, -0.7071067812",
            "3.1415926536, -1.0000000000"
    })
    void shouldCalculateTableValues(BigDecimal x, BigDecimal y) {
        assertClose(expected(y.toPlainString()), cosine.calculate(x, PRECISION));
    }

    @Property
    @Label("cos(x) = cos(-x)")
    void shouldBeEven(@ForAll @DoubleRange(min = -10.0, max = 10.0) double x) {
        BigDecimal input = BigDecimal.valueOf(x);
        BigDecimal actual = cosine.calculate(input, PRECISION);
        BigDecimal mirrored = cosine.calculate(input.negate(), PRECISION);

        assertClose(actual, mirrored);
    }

    @Property
    @Label("cos(x) = cos(x + 2pi)")
    void shouldBePeriodic(@ForAll @DoubleRange(min = -10.0, max = 10.0) double x) {
        BigDecimal input = BigDecimal.valueOf(x);
        BigDecimal actual = cosine.calculate(input, PRECISION);
        BigDecimal periodic = cosine.calculate(input.add(TWO_PI), PRECISION);

        assertClose(actual, periodic);
    }
}
