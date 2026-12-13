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
        // Arrange – create a mock Converter (the method does not use it, but it must be supplied)
        Converter converter = Mockito.mock(Converter.class);

        // Case 1: Positive duration with nanoseconds
        Duration d1 = Duration.ofSeconds(5, 123_456_789);
        BigInteger expected1 = BigInteger.valueOf(5L)
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(123_456_789L));
        assertEquals("Positive duration conversion failed", expected1,
                DurationConversions.toBigInteger(d1, converter));

        // Case 2: Zero duration
        Duration d2 = Duration.ZERO;
        assertEquals("Zero duration conversion failed", BigInteger.ZERO,
                DurationConversions.toBigInteger(d2, converter));

        // Case 3: Negative duration (seconds negative, nanos positive)
        Duration d3 = Duration.ofSeconds(-3, 500_000_000); // equals -2.5 seconds
        BigInteger expected3 = BigInteger.valueOf(-3L)
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(500_000_000L));
        assertEquals("Negative duration conversion failed", expected3,
                DurationConversions.toBigInteger(d3, converter));
    }
}
