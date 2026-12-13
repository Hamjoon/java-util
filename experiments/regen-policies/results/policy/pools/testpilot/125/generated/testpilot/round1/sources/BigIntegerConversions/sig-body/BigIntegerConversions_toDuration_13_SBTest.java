package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.time.Duration;
import org.mockito.Mockito;

/**
 * Tests for {@link BigIntegerConversions#toDuration(Object, Converter)}.
 */
public class BigIntegerConversions_toDuration_13_SBTest {

    @Test
    public void testToDuration() {
        // The Converter argument is not used by the implementation, but we provide a mock
        // to satisfy the method signature.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Zero nanoseconds → Duration.ZERO
        Duration dZero = BigIntegerConversions.toDuration(BigInteger.ZERO, converter);
        assertEquals(Duration.ZERO, dZero);

        // 2. Positive nanoseconds less than one second
        BigInteger biNanos = BigInteger.valueOf(123L);
        Duration dNanos = BigIntegerConversions.toDuration(biNanos, converter);
        assertEquals(Duration.ofNanos(123L), dNanos);

        // 3. Multiple seconds with a remainder (3 seconds + 5 nanoseconds)
        BigInteger biMixed = BigInteger.valueOf(3_000_000_005L);
        Duration dMixed = BigIntegerConversions.toDuration(biMixed, converter);
        assertEquals(Duration.ofSeconds(3, 5), dMixed);

        // 4. Negative nanoseconds (‑1.5 seconds = ‑2 seconds + 500 000 000 nanoseconds after normalization)
        BigInteger biNegative = BigInteger.valueOf(-1_500_000_000L);
        Duration dNegative = BigIntegerConversions.toDuration(biNegative, converter);
        Duration expectedNegative = Duration.ofSeconds(-2, 500_000_000);
        assertEquals(expectedNegative, dNegative);
    }
}
