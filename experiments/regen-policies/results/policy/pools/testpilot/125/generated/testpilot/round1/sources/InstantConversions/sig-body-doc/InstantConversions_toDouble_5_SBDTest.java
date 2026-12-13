package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import org.mockito.Mockito;

public class InstantConversions_toDouble_5_SBDTest {

    @Test
    public void testToDouble() {
        // Arrange – a normal instant with sub‑second precision
        Instant instant = Instant.ofEpochSecond(1L, 500_000_000L); // 1.5 seconds
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        double result = InstantConversions.toDouble(instant, mockConverter);

        // Assert – exact value (double can represent 0.5 exactly)
        assertEquals(1.5d, result, 0.0d);

        // Additional check – negative epoch second with positive nanos should yield a negative fractional value
        Instant negativeInstant = Instant.ofEpochSecond(-1L, 500_000_000L); // -0.5 seconds
        double negativeResult = InstantConversions.toDouble(negativeInstant, mockConverter);
        assertEquals(-0.5d, negativeResult, 0.0d);

        // Verify that a non‑Instant argument throws a ClassCastException
        try {
            InstantConversions.toDouble("not an instant", mockConverter);
            fail("Expected ClassCastException when passing a non‑Instant object");
        } catch (ClassCastException expected) {
            // expected path – test passes
        }
    }
}
