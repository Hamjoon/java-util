package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;

public class InstantConversions_toDouble_5_SBDTest {

    @Test
    public void testToDouble() {
        // Simple positive instant with nanosecond fraction
        Instant pos = Instant.ofEpochSecond(123L, 456_789_012L);
        double expectedPos = 123L + 456_789_012L / 1_000_000_000.0;
        double actualPos = InstantConversions.toDouble(pos, (Converter) null);
        assertEquals("Positive instant conversion failed", expectedPos, actualPos, 1e-12);

        // Negative instant where nanos are positive (should offset the negative seconds)
        Instant neg = Instant.ofEpochSecond(-2L, 250_000_000L);
        // -2 seconds + 0.25 seconds = -1.75 seconds
        double expectedNeg = -1.75;
        double actualNeg = InstantConversions.toDouble(neg, (Converter) null);
        assertEquals("Negative instant conversion failed", expectedNeg, actualNeg, 1e-12);
    }
}
