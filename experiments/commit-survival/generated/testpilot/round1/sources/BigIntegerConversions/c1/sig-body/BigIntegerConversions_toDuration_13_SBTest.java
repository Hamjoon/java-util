package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.time.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class BigIntegerConversions_toDuration_13_SBTest {

    @Test
    public void testToDuration() {
        // ----- simple positive value (5 seconds + 123,456,789 nanoseconds) -----
        BigInteger nanoseconds = BigInteger.valueOf(5L)
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(123_456_789L));

        Duration result = BigIntegerConversions.toDuration(nanoseconds, null);
        assertEquals(Duration.ofSeconds(5, 123_456_789), result);

        // ----- zero value -----
        Duration zeroResult = BigIntegerConversions.toDuration(BigInteger.ZERO, null);
        assertEquals(Duration.ZERO, zeroResult);

        // ----- large value that exceeds Long.MAX_VALUE in nanoseconds -----
        // Use a value that forces the method to rely on divideAndRemainder logic.
        BigInteger largeNanoseconds = new BigInteger("9223372036854775807"); // Long.MAX_VALUE
        Duration largeResult = BigIntegerConversions.toDuration(largeNanoseconds, null);

        // Compute the expected Duration using the same arithmetic as the implementation.
        BigInteger[] divRem = largeNanoseconds.divideAndRemainder(BigInteger.valueOf(1_000_000_000L));
        Duration expectedLarge = Duration.ofSeconds(divRem[0].longValue(), divRem[1].intValue());

        assertEquals(expectedLarge, largeResult);
    }
}
