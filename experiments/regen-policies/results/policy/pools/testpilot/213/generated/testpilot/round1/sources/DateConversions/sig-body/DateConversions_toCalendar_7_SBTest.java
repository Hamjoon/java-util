package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;
import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toCalendar(Object, Converter)}.
 */
public class DateConversions_toCalendar_7_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange – a mock Converter (its behaviour is not required for the simple cases we test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // -----------------------------------------------------------------
        // 1) Pass a Long value (epoch milliseconds) and verify the Calendar
        // -----------------------------------------------------------------
        long epochMillis = 1622548800000L; // 2021‑06‑01T12:00:00Z
        Calendar calFromLong = DateConversions.toCalendar(epochMillis, mockConverter);
        assertNotNull("Calendar should not be null when a Long is supplied", calFromLong);
        assertEquals("Calendar time should match the supplied long value",
                     epochMillis, calFromLong.getTimeInMillis());

        // ---------------------------------------------------------------
        // 2) Pass a java.util.Date instance and verify the Calendar result
        // ---------------------------------------------------------------
        Date date = new Date(epochMillis);
        Calendar calFromDate = DateConversions.toCalendar(date, mockConverter);
        assertNotNull("Calendar should not be null when a Date is supplied", calFromDate);
        assertEquals("Calendar time should match the Date's time",
                     epochMillis, calFromDate.getTimeInMillis());
    }
}
