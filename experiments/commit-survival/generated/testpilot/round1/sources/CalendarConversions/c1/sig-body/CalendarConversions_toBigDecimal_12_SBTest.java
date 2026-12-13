package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.math.BigDecimal;
import org.mockito.Mockito;

/**
 * Tests for {@link CalendarConversions#toBigDecimal(Object, Converter)}.
 */
public class CalendarConversions_toBigDecimal_12_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: create a Calendar set to a known epoch millisecond value that is
        // exactly divisible by BigDecimalConversions.GRAND (which is 1000 in the library).
        long epochMillis = 1_609_459_200_000L; // 2021‑01‑01T00:00:00.000Z
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMillis);

        // The Converter argument is not used by the method, but we provide a mock
        // to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Expected result: epochMillis divided by GRAND.
        BigDecimal expected = new BigDecimal(epochMillis).divide(BigDecimalConversions.GRAND);

        // Act: invoke the method under test.
        BigDecimal actual = CalendarConversions.toBigDecimal(cal, mockConverter);

        // Assert: the result matches the expected value.
        assertEquals("The BigDecimal conversion should match the expected value",
                     expected, actual);
    }
}
