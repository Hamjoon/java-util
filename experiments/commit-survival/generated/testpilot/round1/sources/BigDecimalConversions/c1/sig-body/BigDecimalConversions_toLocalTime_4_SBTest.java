package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import java.time.LocalTime;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class BigDecimalConversions_toLocalTime_4_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);

        // ---- Successful conversion ----
        BigDecimal validSeconds = new BigDecimal("1.5"); // 1.5 seconds = 00:00:01.500
        LocalTime expected = LocalTime.of(0, 0, 1, 500_000_000);
        LocalTime actual = BigDecimalConversions.toLocalTime(validSeconds, converter);
        assertEquals("Conversion of 1.5 seconds should yield 00:00:01.500", expected, actual);

        // ---- Failure conversion (negative value) ----
        BigDecimal negativeSeconds = new BigDecimal("-1");
        try {
            BigDecimalConversions.toLocalTime(negativeSeconds, converter);
            fail("Expected IllegalArgumentException for negative seconds");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("must be >= 0 && <= 86399.999999999"));
        }

        // ---- Failure conversion (value exceeding a day) ----
        BigDecimal tooLargeSeconds = new BigDecimal("86400"); // exactly one day, out of range
        try {
            BigDecimalConversions.toLocalTime(tooLargeSeconds, converter);
            fail("Expected IllegalArgumentException for seconds exceeding a day");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("must be >= 0 && <= 86399.999999999"));
        }
    }
}
