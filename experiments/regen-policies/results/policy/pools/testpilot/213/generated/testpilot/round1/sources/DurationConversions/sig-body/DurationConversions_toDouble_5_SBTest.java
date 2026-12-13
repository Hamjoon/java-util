package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Duration;

public class DurationConversions_toDouble_5_SBTest {

    @Test
    public void testToDouble() {
        // Arrange – create a mock Converter (the implementation does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Positive duration with seconds and nanos
        Duration pos = Duration.ofSeconds(5, 250_000_000); // 5.250 seconds
        double posResult = DurationConversions.toDouble(pos, mockConverter);
        double posExpected = 5 + 250_000_000d / 1_000_000_000d;
        assertEquals("Positive duration conversion failed", posExpected, posResult, 1e-12);

        // 2. Negative duration (seconds and nanos)
        Duration neg = Duration.ofSeconds(-3).minusNanos(500_000_000); // -3.5 seconds
        double negResult = DurationConversions.toDouble(neg, mockConverter);
        double negExpected = -3 - 500_000_000d / 1_000_000_000d;
        assertEquals("Negative duration conversion failed", negExpected, negResult, 1e-12);

        // 3. Zero duration
        Duration zero = Duration.ZERO;
        double zeroResult = DurationConversions.toDouble(zero, mockConverter);
        assertEquals("Zero duration conversion failed", 0.0, zeroResult, 0.0);
    }
}
