package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;

/**
 * Tests for {@link InstantConversions#toDouble(Object, Converter)}.
 */
public class InstantConversions_toDouble_5_SBTest {

    @Test
    public void testToDouble() {
        // Arrange – a known instant (1 second + 500,000,000 nanoseconds = 1.5 seconds)
        Instant instant = Instant.ofEpochSecond(1L, 500_000_000L);
        Converter mockConverter = null; // the method does not use the converter

        // Act
        double result = InstantConversions.toDouble(instant, mockConverter);

        // Assert – the conversion should be exact to within a tiny epsilon
        assertEquals("Instant should be converted to its exact double representation", 1.5, result, 1e-12);

        // Additional check: passing a non‑Instant should result in a ClassCastException
        try {
            InstantConversions.toDouble("not an instant", mockConverter);
            fail("Expected ClassCastException when passing a non‑Instant object");
        } catch (ClassCastException expected) {
            // expected path – nothing to do
        }
    }
}
