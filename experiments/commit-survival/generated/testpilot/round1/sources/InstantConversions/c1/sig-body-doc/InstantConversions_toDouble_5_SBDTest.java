package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;

public class InstantConversions_toDouble_5_SBDTest {

    @Test
    public void testToDouble() {
        // 1. Epoch (zero)
        Instant epoch = Instant.EPOCH;
        double epochResult = InstantConversions.toDouble(epoch, null);
        assertEquals(0.0, epochResult, 0.0);

        // 2. Positive instant with nanosecond fraction
        Instant positive = Instant.ofEpochSecond(12_345L, 678_900_000L); // 12,345.6789 seconds
        double positiveResult = InstantConversions.toDouble(positive, null);
        double expectedPositive = 12_345.6789;
        assertEquals(expectedPositive, positiveResult, 1e-12);

        // 3. Negative instant with nanosecond fraction (Java normalises the sign)
        // Instant.ofEpochSecond(-10, 500_000_000) == -9.5 seconds
        Instant negative = Instant.ofEpochSecond(-10L, 500_000_000L);
        double negativeResult = InstantConversions.toDouble(negative, null);
        double expectedNegative = -9.5;
        assertEquals(expectedNegative, negativeResult, 1e-12);
    }
}
