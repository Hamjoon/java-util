package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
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
        Converter mockConverter = Mockito.mock(Converter.class); // not used by the method

        // Act – convert the Double to a Calendar
        Calendar cal = DoubleConversions.toCalendar(epochMillis, mockConverter);

        // Assert – the Calendar is not null and holds the correct instant
        assertNotNull("Resulting Calendar should not be null", cal);
        // Force UTC to avoid test failures on machines with different default zones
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
