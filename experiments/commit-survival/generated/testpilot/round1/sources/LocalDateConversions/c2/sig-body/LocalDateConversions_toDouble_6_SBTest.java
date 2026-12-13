package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;

public class LocalDateConversions_toDouble_6_SBTest {

    @Test
    public void testToDouble() {
        // Arrange: an Instant with a known epoch second and millisecond fraction
        long epochSecond = 1_234_567_890L;          // seconds since epoch
        int   milliFraction = 123;                  // additional milliseconds
        Instant instant = Instant.ofEpochSecond(epochSecond, milliFraction * 1_000_000L);
        // Expected double value: epoch milliseconds divided by 1000.0
        double expected = (epochSecond * 1000L + milliFraction) / 1000.0;

        // Act: call the method under test (converter argument is not needed for Instant)
        double result = LocalDateConversions.toDouble(instant, null);

        // Assert: the result matches the expected value within a tiny tolerance
        assertEquals("Conversion of Instant to double seconds failed", expected, result, 1e-12);
    }
}
