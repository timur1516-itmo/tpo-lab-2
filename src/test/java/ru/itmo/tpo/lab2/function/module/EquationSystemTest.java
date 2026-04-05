package ru.itmo.tpo.lab2.function.module;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.itmo.tpo.lab2.EquationSystem;
import ru.itmo.tpo.lab2.log.BaseNLogarithm;
import ru.itmo.tpo.lab2.log.NaturalLogarithm;
import ru.itmo.tpo.lab2.trig.*;

import java.math.BigDecimal;

import static ru.itmo.tpo.lab2.TestSupport.PRECISION;
import static ru.itmo.tpo.lab2.TestSupport.assertClose;
import static ru.itmo.tpo.lab2.TestSupport.expected;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EquationSystemTest {
    private EquationSystem equationSystem;

    @BeforeEach
    void init() {
        Sine sine = new Sine();
        Cosine cosine = new Cosine(sine);
        Secant secant = new Secant(cosine);
        Cosecant cosecant = new Cosecant(sine);
        Cotangent cotangent = new Cotangent(sine, cosine);
        NaturalLogarithm naturalLogarithm = new NaturalLogarithm();
        equationSystem = new EquationSystem(
                sine,
                secant,
                cosecant,
                cotangent,
                naturalLogarithm,
                new BaseNLogarithm(2, naturalLogarithm),
                new BaseNLogarithm(3, naturalLogarithm)
        );
    }

    @Test
    void shouldRejectNullArgument() {
        assertThrows(NullPointerException.class, () -> equationSystem.calculate(null, PRECISION));
        assertThrows(NullPointerException.class, () -> equationSystem.calculate(BigDecimal.ONE, null));
    }

    @Test
    void shouldRejectInvalidPrecisionValue() {
        assertThrows(ArithmeticException.class, () -> equationSystem.calculate(BigDecimal.ONE, BigDecimal.ZERO));
        assertThrows(ArithmeticException.class, () -> equationSystem.calculate(BigDecimal.ONE, BigDecimal.valueOf(-0.1)));
        assertThrows(ArithmeticException.class, () -> equationSystem.calculate(BigDecimal.ONE, BigDecimal.ONE));
    }

    @ParameterizedTest(name = "f({0}) = {1}")
    @DisplayName("Проверка значений f(x)")
    @CsvSource({
            "-6.2831853072, NaN",
            "-5.9500701536, 0.0752486461",
            "-5.6169500000, 0.2971138000",
            "-5.1646699804, 0.7835888207",
            "-4.7123889804, NaN",
            "-4.2601089804, 0.7835897753",
            "-3.8078300000, 0.2971157000",
            "-3.4747126536, 0.0752506804",
            "-3.1415926536, NaN",
            "-2.8084718268, 0.3034291678",
            "-2.4753500000, NaN",
            "-2.3284900000, 0.9347902502",
            "-2.1816300000, 0.0000000000",
            "-1.8762131634, 0.5892202838",
            "-1.5707963268, NaN",
            "-1.2653831634, 0.5892288767",
            "-0.9599700000, 0.0000000000",
            "-0.6662400000, NaN",
            "-0.3331200000, 0.3034265614",
            "0.0000000000, NaN"
    })
    void shouldCalculateTableValues(BigDecimal x, String y) {
        if ("NaN".equals(y)) {
            assertThrows(ArithmeticException.class, () -> equationSystem.calculate(x, PRECISION));
            return;
        }

        assertClose(expected(y), equationSystem.calculate(x, PRECISION));
    }
}
