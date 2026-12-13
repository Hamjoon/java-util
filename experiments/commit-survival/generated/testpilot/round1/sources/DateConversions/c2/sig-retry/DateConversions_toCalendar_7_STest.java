package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toCalendar(Object, Converter)}.
 */
public class DateConversions_toCalendar_7_STest {

    @Test
    public void testToCalendar() {
        // Arrange – a known instant in time
        long epochMillis = 1622548800000L; // 2021‑06‑01T12:00:00Z
        Date date = new Date(epochMillis);

        // Create a mock Converter that returns a non‑null ConverterOptions instance
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions options = new ConverterOptions(); // default options are fine for this test
        Mockito.when(mockConverter.getOptions()).thenReturn(options);

        // Act – convert a java.util.Date
        Calendar calFromDate = DateConversions.toCalendar(date, mockConverter);

        // Assert – a Calendar is produced with the same instant
        assertNotNull("Calendar should not be null when converting a Date", calFromDate);
        assertEquals("Calendar time should match the Date time", epochMillis, calFromDate.getTimeInMillis());

        // Act – pass an existing Calendar through the method
        Calendar originalCal = Calendar.getInstance();
        originalCal.setTimeInMillis(epochMillis);
        Calendar calFromCalendar = DateConversions.toCalendar(originalCal, mockConverter);

        // Assert – the same Calendar instance is returned (no copy)
        assertSame("When a Calendar is supplied, the same instance should be returned",
                originalCal, calFromCalendar);
    }
}
