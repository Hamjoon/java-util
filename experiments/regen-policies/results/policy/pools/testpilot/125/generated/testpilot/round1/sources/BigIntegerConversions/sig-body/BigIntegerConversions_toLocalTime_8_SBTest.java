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
        Converter mockConverter = Mockito.mock(Converter.class);

        // ---- Valid conversions ----
        // 0 nanoseconds -> 00:00
        LocalTime midnight = BigIntegerConversions.toLocalTime(BigInteger.ZERO, mockConverter);
        assertEquals(LocalTime.MIDNIGHT, midnight);

        // Maximum valid nanosecond value (one nanosecond before 24h)
        long maxValidNanos = 86_399_999_999_999L; // 23:59:59.999999999
        BigInteger maxValid = BigInteger.valueOf(maxValidNanos);
        LocalTime maxTime = BigIntegerConversions.toLocalTime(maxValid, mockConverter);
        assertEquals(LocalTime.ofNanoOfDay(maxValidNanos), maxTime);

        // ---- Invalid conversions ----
        // Negative value should cause IllegalArgumentException
        try {
            BigIntegerConversions.toLocalTime(BigInteger.valueOf(-1L), mockConverter);
            fail("Expected IllegalArgumentException for negative value");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Input value [-1] for conversion to LocalTime"));
        }

        // Value equal to or greater than 24h in nanoseconds should also fail
        try {
            BigIntegerConversions.toLocalTime(BigInteger.valueOf(86_400_000_000_000L), mockConverter);
            fail("Expected IllegalArgumentException for value >= 24h");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Input value [86400000000000] for conversion to LocalTime"));
        }
    }
}
