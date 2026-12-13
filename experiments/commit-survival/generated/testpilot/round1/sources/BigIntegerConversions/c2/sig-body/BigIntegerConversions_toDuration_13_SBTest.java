package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Duration;

import static org.junit.Assert.assertEquals;

public class BigIntegerConversions_toDuration_13_SBTest {

    @Test
    public void testToDuration() {
        // The method does not use the Converter, but we must supply one.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1) Zero nanoseconds → Duration.ZERO
        BigInteger zero = BigInteger.ZERO;
        Duration durationZero = BigIntegerConversions.toDuration(zero, mockConverter);
        assertEquals(Duration.ZERO, durationZero);

        // 2) Positive nanoseconds (1.5 seconds)
        BigInteger positive = new BigInteger("1500000000"); // 1,500,000,000 ns
        Duration durationPositive = BigIntegerConversions.toDuration(positive, mockConverter);
        assertEquals(Duration.ofSeconds(1, 500_000_000), durationPositive);

        // 3) Negative nanoseconds (‑2.5 seconds)
        BigInteger negative = new BigInteger("-2500000000"); // -2,500,000,000 ns
        Duration durationNegative = BigIntegerConversions.toDuration(negative, mockConverter);
        // divideAndRemainder yields seconds = -2, nanos = -500_000_000
        Duration expectedNegative = Duration.ofSeconds(-2, -500_000_000);
        assertEquals(expectedNegative, durationNegative);
    }
}
