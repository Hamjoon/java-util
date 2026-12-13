package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Duration;
import java.math.BigInteger;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class DurationConversions_toBigInteger_4_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange – a mock Converter (not used by the method but required by the signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Positive duration
        Duration positive = Duration.ofSeconds(5, 123_456_789);
        BigInteger expectedPositive = BigInteger.valueOf(5L * 1_000_000_000L + 123_456_789L);
        assertEquals("Positive duration conversion failed",
                expectedPositive,
                DurationConversions.toBigInteger(positive, mockConverter));

        // Zero duration
        Duration zero = Duration.ZERO;
        assertEquals("Zero duration conversion failed",
                BigInteger.ZERO,
                DurationConversions.toBigInteger(zero, mockConverter));

        // Negative duration (seconds and nanos both negative)
        Duration negative = Duration.ofSeconds(-2, -500_000_000);
        BigInteger expectedNegative = BigInteger.valueOf(-2L * 1_000_000_000L - 500_000_000L);
        assertEquals("Negative duration conversion failed",
                expectedNegative,
                DurationConversions.toBigInteger(negative, mockConverter));
    }
}
