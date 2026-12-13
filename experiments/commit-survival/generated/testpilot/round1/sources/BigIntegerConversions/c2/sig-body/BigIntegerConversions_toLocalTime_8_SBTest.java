package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigInteger;
import java.time.LocalTime;

public class BigIntegerConversions_toLocalTime_8_SBTest {

    @Test
    public void testToLocalTime() {
        // valid conversion: midnight (0 nanoseconds)
        BigInteger zeroNanos = BigInteger.valueOf(0L);
        LocalTime resultMidnight = BigIntegerConversions.toLocalTime(zeroNanos, null);
        assertEquals(LocalTime.MIDNIGHT, resultMidnight);

        // valid conversion: 1 hour = 3_600_000_000_000 nanoseconds
        BigInteger oneHourNanos = BigInteger.valueOf(3_600_000_000_000L);
        LocalTime resultOneHour = BigIntegerConversions.toLocalTime(oneHourNanos, null);
        assertEquals(LocalTime.of(1, 0), resultOneHour);

        // invalid conversion: negative nanoseconds
        try {
            BigIntegerConversions.toLocalTime(BigInteger.valueOf(-1L), null);
            fail("Expected IllegalArgumentException for negative value");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("must be >= 0 && <= 86399999999999"));
        }

        // invalid conversion: nanoseconds exceeding a day (24h = 86_400_000_000_000)
        BigInteger tooLargeNanos = BigInteger.valueOf(86_400_000_000_000L);
        try {
            BigIntegerConversions.toLocalTime(tooLargeNanos, null);
            fail("Expected IllegalArgumentException for value larger than a day");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("must be >= 0 && <= 86399999999999"));
        }
    }
}
