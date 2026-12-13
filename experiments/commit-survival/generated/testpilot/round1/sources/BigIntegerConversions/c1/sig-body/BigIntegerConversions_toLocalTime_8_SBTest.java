package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.time.LocalTime;

public class BigIntegerConversions_toLocalTime_8_SBTest {

    @Test
    public void testToLocalTime() {
        // The method does not use the Converter, but we must supply one.
        Converter mockConverter = Mockito.mock(Converter.class);

        // ----- Valid conversions -----
        // 0 nanoseconds -> 00:00
        BigInteger zero = BigInteger.ZERO;
        LocalTime resultZero = BigIntegerConversions.toLocalTime(zero, mockConverter);
        assertEquals(LocalTime.MIDNIGHT, resultZero);

        // 3_600_000_000_000 nanoseconds = 1 hour -> 01:00
        BigInteger oneHourNs = BigInteger.valueOf(3_600_000_000_000L);
        LocalTime resultOneHour = BigIntegerConversions.toLocalTime(oneHourNs, mockConverter);
        assertEquals(LocalTime.of(1, 0), resultOneHour);

        // ----- Invalid conversions (should throw IllegalArgumentException) -----
        // Negative value
        BigInteger negative = BigInteger.valueOf(-1);
        try {
            BigIntegerConversions.toLocalTime(negative, mockConverter);
            fail("Expected IllegalArgumentException for negative value");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Input value [-1]"));
        }

        // Value larger than the maximum nanoseconds in a day (86_400_000_000_000)
        BigInteger tooLarge = BigInteger.valueOf(86_400_000_000_000L);
        try {
            BigIntegerConversions.toLocalTime(tooLarge, mockConverter);
            fail("Expected IllegalArgumentException for value exceeding a day");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Input value [86400000000000]"));
        }
    }
}
