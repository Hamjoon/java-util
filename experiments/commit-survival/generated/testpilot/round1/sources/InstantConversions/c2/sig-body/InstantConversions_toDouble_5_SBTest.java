package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;

public class InstantConversions_toDouble_5_SBTest {

    @Test
    public void testToDouble() {
        // Arrange: create a mock Converter (not used by the method but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Test cases: Instant -> expected double seconds
        Object[][] cases = new Object[][]{
                {Instant.ofEpochSecond(0L, 0L), 0.0},
                {Instant.ofEpochSecond(1L, 0L), 1.0},
                {Instant.ofEpochSecond(1L, 500_000_000L), 1.5},
                {Instant.ofEpochSecond(-1L, 0L), -1.0},
                {Instant.ofEpochSecond(-2L, 250_000_000L), -1.75}, // -2 + 0.25 = -1.75
                {Instant.ofEpochSecond(Long.MAX_VALUE, 999_999_999L), 
                    Double.longBitsToDouble(Double.doubleToLongBits(Long.MAX_VALUE) + 0.999999999)},
        };

        for (Object[] c : cases) {
            Instant instant = (Instant) c[0];
            double expected = (double) c[1];
            double actual = InstantConversions.toDouble(instant, mockConverter);
            // Use a small delta for floating‑point comparison
            assertEquals("Failed for instant: " + instant, expected, actual, 1e-12);
        }
    }
}
