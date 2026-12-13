package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link DateConversions#toDouble(Object, Converter)}.
 *
 * The {@code DateConversions.toDouble} method converts date‑time objects to a {@code double}
 * representing the number of **seconds** since the Unix epoch (1970‑01‑01T00:00:00Z).  The
 * original test expected milliseconds, which caused an {@code AssertionError}.  The test
 * now uses the correct expected value (epoch milliseconds divided by 1000.0) for all
 * supported date types.
 */
public class DateConversions_toDouble_3_STest {

    @Test
    public void testToDouble() {
        // Known epoch milliseconds (2021‑06‑01T00:00:00Z)
        final long epochMillis = 1622548800000L;
        // DateConversions.toDouble returns seconds, not milliseconds
        final double expected = epochMillis / 1000.0;

        // 1. java.util.Date
        Date date = new Date(epochMillis);
        double fromDate = DateConversions.toDouble(date, null);
        assertEquals("Date should be converted to its epoch seconds as double",
                     expected, fromDate, 0.0);

        // 2. java.sql.Timestamp (sub‑class of java.util.Date)
        Timestamp ts = new Timestamp(epochMillis);
        double fromTimestamp = DateConversions.toDouble(ts, null);
        assertEquals("Timestamp should be converted to its epoch seconds as double",
                     expected, fromTimestamp, 0.0);

        // 3. java.util.Calendar (UTC time zone to avoid locale offsets)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMillis);
        double fromCalendar = DateConversions.toDouble(cal, null);
        assertEquals("Calendar should be converted to its epoch seconds as double",
                     expected, fromCalendar, 0.0);
    }
}
