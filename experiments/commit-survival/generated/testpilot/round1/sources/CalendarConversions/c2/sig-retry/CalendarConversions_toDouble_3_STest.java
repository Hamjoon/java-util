package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link CalendarConversions#toDouble(Object, Converter)}.
 */
public class CalendarConversions_toDouble_3_STest {

    @Test
    public void testToDouble() {
        // ---- 1. Calendar instance ----
        // Use a fixed instant: 2020‑01‑01T00:00:00.000Z
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(2020, Calendar.JANUARY, 1, 0, 0, 0);
        long expectedMillis = cal.getTimeInMillis();
        // CalendarConversions.toDouble returns epoch seconds as a double
        double expectedSeconds = expectedMillis / 1000.0;

        double actualFromCalendar = CalendarConversions.toDouble(cal, (Converter) null);
        assertEquals("Calendar should be converted to its epoch seconds as double",
                expectedSeconds, actualFromCalendar, 0.0);

        // ---- 2. java.util.Date instance ----
        Date date = new Date(expectedMillis);
        double actualFromDate = CalendarConversions.toDouble(date, (Converter) null);
        assertEquals("Date should be converted to its epoch seconds as double",
                expectedSeconds, actualFromDate, 0.0);

        // ---- 3. Number (Integer) instance ----
        Integer intValue = 42;
        double actualFromInteger = CalendarConversions.toDouble(intValue, (Converter) null);
        assertEquals("Integer should be converted to its double value",
                42.0, actualFromInteger, 0.0);

        // ---- 4. Null input ----
        double actualFromNull = CalendarConversions.toDouble(null, (Converter) null);
        assertEquals("Null should be converted to 0.0", 0.0, actualFromNull, 0.0);
    }
}
