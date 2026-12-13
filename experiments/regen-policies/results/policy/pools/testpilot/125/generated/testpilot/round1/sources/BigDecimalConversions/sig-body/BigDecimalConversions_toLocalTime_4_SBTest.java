package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalTime;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class BigDecimalConversions_toLocalTime_4_SBTest {

    @Test
    public void testToLocalTime() {
        // Converter is not used by the method, but we provide a mock to satisfy the signature.
        Converter converter = Mockito.mock(Converter.class);

        // ----- Valid conversions -----
        // 0 seconds -> 00:00
        assertEquals(LocalTime.MIDNIGHT,
                BigDecimalConversions.toLocalTime(BigDecimal.ZERO, converter));

        // 1.5 seconds -> 00:00:01.500000000
        BigDecimal onePointFive = new BigDecimal("1.5");
        LocalTime expectedOnePointFive = LocalTime.ofNanoOfDay(1_500_000_000L);
        assertEquals(expectedOnePointFive,
                BigDecimalConversions.toLocalTime(onePointFive, converter));

        // Maximum allowed value 86399.999999999 seconds -> 23:59:59.999999999
        BigDecimal max = new BigDecimal("86399.999999999");
        LocalTime expectedMax = LocalTime.of(23, 59, 59, 999_999_999);
        assertEquals(expectedMax,
                BigDecimalConversions.toLocalTime(max, converter));

        // ----- Invalid conversions (expect IllegalArgumentException) -----
        // Negative value
        try {
            BigDecimalConversions.toLocalTime(new BigDecimal("-0.1"), converter);
            fail("Expected IllegalArgumentException for negative input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("must be >= 0"));
        }

        // Value greater than the number of seconds in a day
        try {
            BigDecimalConversions.toLocalTime(new BigDecimal("86400"), converter);
            fail("Expected IllegalArgumentException for value exceeding the day");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("<= 86399.999999999"));
        }
    }
}
