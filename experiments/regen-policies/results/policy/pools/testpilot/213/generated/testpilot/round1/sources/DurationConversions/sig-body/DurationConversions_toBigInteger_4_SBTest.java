package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import org.junit.Test;
import java.time.Duration;
import java.math.BigInteger;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DurationConversions#toBigInteger(Object, Converter)}.
 */
public class DurationConversions_toBigInteger_4_SBTest {

    @Test
    public void testToBigInteger() {
        // Mock Converter – not used by the implementation but required by the signature
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Typical positive duration with seconds and nanos
        Duration d1 = Duration.ofSeconds(5, 123_456_789);
        BigInteger expected1 = BigInteger.valueOf(5L)
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(123_456_789L));
        assertEquals("Positive duration conversion failed", expected1,
                DurationConversions.toBigInteger(d1, mockConverter));

        // 2. Zero duration
        Duration d2 = Duration.ZERO;
        assertEquals("Zero duration conversion failed", BigInteger.ZERO,
                DurationConversions.toBigInteger(d2, mockConverter));

        // 3. Large duration to ensure no overflow in the conversion logic
        long largeSeconds = Long.MAX_VALUE / 2; // a safely large value
        Duration d3 = Duration.ofSeconds(largeSeconds, 999_999_999);
        BigInteger expected3 = BigInteger.valueOf(largeSeconds)
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(999_999_999L));
        assertEquals("Large duration conversion failed", expected3,
                DurationConversions.toBigInteger(d3, mockConverter));
    }
}
