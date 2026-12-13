package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Duration;
import org.mockito.Mockito;

public class DurationConversions_toDouble_5_SBTest {

    @Test
    public void testToDouble() {
        // Mock Converter – not used by the implementation but required by the signature
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Zero duration
        Duration zero = Duration.ZERO;
        double zeroResult = DurationConversions.toDouble(zero, mockConverter);
        assertEquals(0.0, zeroResult, 0.0);

        // 2. Positive seconds with nanos
        Duration pos = Duration.ofSeconds(5, 500_000_000); // 5.5 seconds
        double posExpected = 5.5;
        double posResult = DurationConversions.toDouble(pos, mockConverter);
        assertEquals(posExpected, posResult, 1e-12);

        // 3. Nanos‑only duration
        Duration nanosOnly = Duration.ofNanos(250); // 250 nanoseconds = 2.5e-7 seconds
        double nanosExpected = 250e-9;
        double nanosResult = DurationConversions.toDouble(nanosOnly, mockConverter);
        assertEquals(nanosExpected, nanosResult, 1e-12);

        // 4. Negative duration (seconds and nanos)
        Duration neg = Duration.ofSeconds(-2, -500_000_000); // normalizes to -2.5 seconds
        double negExpected = -2.5;
        double negResult = DurationConversions.toDouble(neg, mockConverter);
        assertEquals(negExpected, negResult, 1e-12);

        // 5. Invalid type should throw ClassCastException
        try {
            DurationConversions.toDouble("not a duration", mockConverter);
            fail("Expected ClassCastException when passing a non‑Duration object");
        } catch (ClassCastException expected) {
            // Expected exception
        }
    }
}
