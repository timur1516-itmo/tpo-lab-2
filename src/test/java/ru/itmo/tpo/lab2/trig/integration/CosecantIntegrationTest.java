package ru.itmo.tpo.lab2.trig.integration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.itmo.tpo.lab2.trig.Cosecant;
import ru.itmo.tpo.lab2.trig.Sine;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CosecantIntegrationTest {
    private static final BigDecimal PRECISION = new BigDecimal("0.0000001");

    @Mock
    private Sine mockSine;

    @Spy
    private Sine spySine = new Sine();

    @Test
    void shouldCallSine() {
        Cosecant cosecant = new Cosecant(spySine);
        cosecant.calculate(new BigDecimal("-2.5"), PRECISION);
        verify(spySine, atLeastOnce()).calculate(any(BigDecimal.class), any(BigDecimal.class));
    }

    @Test
    void shouldCalculateWithMockSine() {
        BigDecimal x = new BigDecimal("-2.5");
        BigDecimal y = new BigDecimal("-1.6709215");
        when(mockSine.calculate(eq(x), any(BigDecimal.class))).thenReturn(new BigDecimal("-0.5984721441039565"));
        Cosecant cosecant = new Cosecant(mockSine);
        assertEquals(y, cosecant.calculate(x, PRECISION));
    }

    @Test
    void shouldThrowWhenSineThrows() {
        when(mockSine.calculate(any(BigDecimal.class), any(BigDecimal.class)))
                .thenThrow(new ArithmeticException("mock failure"));

        Cosecant cosecant = new Cosecant(mockSine);

        assertThrows(ArithmeticException.class, () -> cosecant.calculate(new BigDecimal("-2.5"), PRECISION));
    }
}
