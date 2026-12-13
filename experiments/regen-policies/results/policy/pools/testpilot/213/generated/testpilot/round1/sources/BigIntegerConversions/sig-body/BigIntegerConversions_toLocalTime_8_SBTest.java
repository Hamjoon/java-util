package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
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
        // Arrange
        Converter converter = Mockito.mock(Converter.class);

        // Valid conversion: 0 nanoseconds -> 00:00
        BigInteger zeroNanos = BigInteger.valueOf(0L);
        LocalTime resultMidnight = BigIntegerConversions.toLocalTime(zeroNanos, converter);
        assertEquals(LocalTime.MIDNIGHT, resultMidnight);

        // Valid conversion: 3_600_000_000_000 nanoseconds (1 hour) -> 01:00
        BigInteger oneHourNanos = BigInteger.valueOf(3_600_000_000_000L);
        LocalTime resultOneHour = BigIntegerConversions.toLocalTime(oneHourNanos, converter);
        assertEquals(LocalTime.of(1, 0), resultOneHour);

        // Invalid conversion: negative nanoseconds should throw IllegalArgumentException
        try {
            BigIntegerConversions.toLocalTime(BigInteger.valueOf(-1L), converter);
            fail("Expected IllegalArgumentException for negative nanoseconds");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Input value [-1] for conversion to LocalTime must be >= 0 && <= 86399999999999"));
        }

        // Invalid conversion: nanoseconds greater than a day should throw IllegalArgumentException
        // One day in nanoseconds = 86_400_000_000_000, max allowed = 86_399_999_999_999
        BigInteger tooLarge = BigInteger.valueOf(86_400_000_000_000L);
        try {
            BigIntegerConversions.toLocalTime(tooLarge, converter);
            fail("Expected IllegalArgumentException for nanoseconds exceeding a day");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Input value [86400000000000] for conversion to LocalTime must be >= 0 && <= 86399999999999"));
        }
    }
}
