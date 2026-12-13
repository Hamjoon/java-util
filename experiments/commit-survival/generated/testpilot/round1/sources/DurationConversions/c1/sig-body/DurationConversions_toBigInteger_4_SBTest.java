package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Duration;
import java.math.BigInteger;
import org.mockito.Mockito;

public class DurationConversions_toBigInteger_4_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);

        // Positive duration: 5 seconds + 123,456,789 nanoseconds
        Duration positive = Duration.ofSeconds(5, 123_456_789);
        BigInteger expectedPositive = BigInteger.valueOf(5L * 1_000_000_000L + 123_456_789L);

        // Negative duration: -3 seconds - 500,000,000 nanoseconds  (= -3.5 seconds)
        Duration negative = Duration.ofSeconds(-3).minusNanos(500_000_000);
        BigInteger expectedNegative = BigInteger.valueOf(-3L * 1_000_000_000L - 500_000_000L);

        // Act & Assert
        assertEquals("Positive duration conversion failed",
                expectedPositive,
                DurationConversions.toBigInteger(positive, converter));

        assertEquals("Negative duration conversion failed",
                expectedNegative,
                DurationConversions.toBigInteger(negative, converter));
    }
}
