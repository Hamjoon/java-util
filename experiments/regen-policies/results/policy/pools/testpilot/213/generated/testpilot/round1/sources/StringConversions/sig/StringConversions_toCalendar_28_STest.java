package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toCalendar(Object, Converter)}.
 */
public class StringConversions_toCalendar_28_STest {

    @Test
    public void testToCalendar() {
        // Arrange – a mock Converter (not used by the implementation for Date/Calendar inputs)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1) Convert a java.util.Date to Calendar
        Date epoch = new Date(0L); // 1970‑01‑01T00:00:00Z
        Calendar calFromDate = StringConversions.toCalendar(epoch, mockConverter);
        assertNotNull("Calendar should not be null when converting a Date", calFromDate);
        assertEquals("Calendar time should match the Date time", epoch.getTime(), calFromDate.getTimeInMillis());

        // 2) Convert an existing Calendar – the method should return the same instance
        Calendar originalCal = new GregorianCalendar();
        originalCal.setTime(epoch);
        Calendar calFromCal = StringConversions.toCalendar(originalCal, mockConverter);
        assertNotNull("Calendar should not be null when converting a Calendar", calFromCal);
        // The implementation returns the original Calendar instance when possible
        assertSame("When a Calendar is supplied, the same instance should be returned", originalCal, calFromCal);
        // Verify the time is still correct
        assertEquals("Returned Calendar should retain the original time", epoch.getTime(), calFromCal.getTimeInMillis());

        // 3) Convert a null reference – the method should return null
        Calendar calFromNull = StringConversions.toCalendar(null, mockConverter);
        assertNull("Converting null should yield null", calFromNull);
    }
}
