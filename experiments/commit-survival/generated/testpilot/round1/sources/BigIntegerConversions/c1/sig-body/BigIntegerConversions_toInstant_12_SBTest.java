package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.time.Instant;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link BigIntegerConversions#toInstant(Object, Converter)}.
 */
public class BigIntegerConversions_toInstant_12_SBTest {

    @Test
    public void testToInstant() {
        // 1️⃣ Zero nanoseconds → epoch start
        BigInteger zero = BigInteger.ZERO;
        Instant instantZero = BigIntegerConversions.toInstant(zero, null);
        assertEquals(Instant.ofEpochSecond(0, 0), instantZero);

        // 2️⃣ Positive nanoseconds that are not a whole second
        // 1,500,000,000 ns = 1 second + 500,000,000 ns
        BigInteger oneAndHalfSec = BigInteger.valueOf(1_500_000_000L);
        Instant expectedHalf = Instant.ofEpochSecond(1, 500_000_000);
        Instant actualHalf = BigIntegerConversions.toInstant(oneAndHalfSec, null);
        assertEquals(expectedHalf, actualHalf);

        // 3️⃣ Large arbitrary nanosecond value – compute expected using the same algorithm
        BigInteger large = new BigInteger("1234567890123456789");
        BigInteger[] parts = large.divideAndRemainder(BigInteger.valueOf(1_000_000_000L));
        Instant expectedLarge = Instant.ofEpochSecond(parts[0].longValue(), parts[1].intValue());
        Instant actualLarge = BigIntegerConversions.toInstant(large, null);
        assertEquals(expectedLarge, actualLarge);
    }
}
