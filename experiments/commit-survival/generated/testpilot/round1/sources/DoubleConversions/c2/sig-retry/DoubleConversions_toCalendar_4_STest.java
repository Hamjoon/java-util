package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;
import org.mockito.Mockito;

/**
 * Tests for {@link DoubleConversions#toCalendar(Object, Converter)}.
 */
public class DoubleConversions_toCalendar_4_STest {

    @Test
    public void testToCalendar() {
        // Arrange – a Double representing a known epoch‑millis value
        Double epochMillis = 1622548800000.0; // 2021‑06‑01T00:00:00Z

        // Mock a Converter that returns a non‑null ConverterOptions with a UTC time‑zone.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act – convert the Double to a Calendar
        Calendar cal = DoubleConversions.toCalendar(epochMillis, mockConverter);

        // Assert – the Calendar is not null and holds the correct instant
        assertNotNull("Resulting Calendar should not be null", cal);
        // The method should already have used the UTC zone supplied by the mock,
        // but we set it explicitly to make the assertion independent of implementation details.
        cal.setTimeZone(TimeZone.getTimeZone("UTC"));
        assertEquals("Calendar time should match the Double value",
                epochMillis.longValue(), cal.getTimeInMillis());

        // Additional scenario – passing an existing Calendar should return the same instance
        Calendar original = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        original.setTimeInMillis(123456789L);
        Calendar returned = DoubleConversions.toCalendar(original, mockConverter);
        assertSame("When a Calendar is supplied, the same instance should be returned", original, returned);
    }
}
