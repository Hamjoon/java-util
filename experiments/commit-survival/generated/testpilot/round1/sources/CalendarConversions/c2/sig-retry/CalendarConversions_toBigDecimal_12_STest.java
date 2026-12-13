package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class CalendarConversions_toBigDecimal_12_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – create a Calendar fixed at a known instant (UTC to avoid timezone offsets)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.clear();                     // clear all fields
        cal.set(2020, Calendar.JANUARY, 1, 0, 0, 0); // 2020‑01‑01T00:00:00Z
        long millis = cal.getTimeInMillis();

        // CalendarConversions.toBigDecimal returns epoch **seconds**, not milliseconds.
        // Convert the expected milliseconds to seconds for the comparison.
        BigDecimal expected = BigDecimal.valueOf(millis / 1000L);

        // Act – convert the Calendar to BigDecimal using the static method
        BigDecimal result = CalendarConversions.toBigDecimal(cal, null);

        // Assert – the conversion should yield the exact epoch‑seconds value as a BigDecimal
        assertNotNull("Result should not be null for a valid Calendar", result);
        assertEquals("BigDecimal conversion of Calendar does not match expected seconds",
                     expected, result);

        // Additional sanity checks
        // Null input should return null
        assertNull("Null input should produce null output",
                   CalendarConversions.toBigDecimal(null, null));

        // A non‑Calendar, non‑Date object should be delegated to the Converter.
        // Here we use a simple mock Converter that returns a constant BigDecimal.
        Converter mockConverter = Mockito.mock(Converter.class);
        BigDecimal mockValue = new BigDecimal("12345.67");
        Mockito.when(mockConverter.convert("dummy", BigDecimal.class)).thenReturn(mockValue);

        BigDecimal delegatedResult = CalendarConversions.toBigDecimal("dummy", mockConverter);
        assertSame("When a non‑Calendar object is supplied, the Converter should be used",
                   mockValue, delegatedResult);
    }
}
