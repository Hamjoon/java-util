package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class CalendarConversions_toBigDecimal_4_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange – create a deterministic Calendar instance in UTC
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 2, 3, 4, 5); // 2020‑01‑02T03:04:05
        cal.set(Calendar.MILLISECOND, 6);            // +6 ms
        long epochMillis = cal.getTimeInMillis();

        // Expected result: epoch millis divided by the GRAND constant
        BigDecimal expected = new BigDecimal(epochMillis).divide(BigDecimalConversions.GRAND);

        // Mock a Converter – the method does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        BigDecimal actual = CalendarConversions.toBigDecimal(cal, mockConverter);

        // Assert – the conversion matches the expected value
        assertEquals("BigDecimal conversion of Calendar should match expected value", expected, actual);

        // Additional sanity check: passing a non‑Calendar should throw a ClassCastException
        try {
            CalendarConversions.toBigDecimal("not a calendar", mockConverter);
            fail("Expected ClassCastException when passing a non‑Calendar object");
        } catch (ClassCastException ignored) {
            // expected path
        }
    }
}
