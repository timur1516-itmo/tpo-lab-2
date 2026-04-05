package ru.itmo.tpo.lab2.trig.integration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.itmo.tpo.lab2.trig.Cosine;
import ru.itmo.tpo.lab2.trig.Sine;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CosineIntegrationTest {
    private static final BigDecimal PRECISION = new BigDecimal("0.0000001");

    @Mock
    private Sine mockSine;

    @Spy
    private Sine spySine = new Sine();

    @Test
    void shouldCallSine() {
        Cosine cosine = new Cosine(spySine);
        cosine.calculate(new BigDecimal("-2.5"), PRECISION);
        verify(spySine, atLeastOnce()).calculate(any(BigDecimal.class), any(BigDecimal.class));
    }

    @Test
    void shouldCalculateWithMockSine() {
        BigDecimal x = new BigDecimal("-2.5");
        BigDecimal y = new BigDecimal("-0.8011436");
        BigDecimal transformedX = new BigDecimal("4.0707963267948965000");
        when(mockSine.calculate(eq(transformedX), any(BigDecimal.class))).thenReturn(y);

        Cosine cosine = new Cosine(mockSine);
        assertEquals(y, cosine.calculate(x, PRECISION));
    }

    @Test
    void shouldThrowWhenSineThrows() {
        when(mockSine.calculate(any(BigDecimal.class), any(BigDecimal.class)))
                .thenThrow(new ArithmeticException("mock failure"));

        Cosine cosine = new Cosine(mockSine);

        assertThrows(ArithmeticException.class, () -> cosine.calculate(new BigDecimal("-2.5"), PRECISION));
    }
}
