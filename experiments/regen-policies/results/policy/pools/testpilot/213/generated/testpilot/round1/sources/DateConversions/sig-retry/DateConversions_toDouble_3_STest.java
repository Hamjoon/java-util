package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link DateConversions#toDouble(Object, Converter)}.
 * The method returns the epoch **seconds** value of the supplied date‑like object
 * as a {@code double}. The test therefore expects the millisecond epoch divided by
 * 1,000. The test covers {@code java.util.Date}, {@code java.sql.Timestamp}
 * and {@code java.util.Calendar}.
 */
public class DateConversions_toDouble_3_STest {

    @Test
    public void testToDouble() {
        // 2021‑06‑01T00:00:00.000Z
        long epochMillis = 1622548800000L;
        double epochSeconds = epochMillis / 1000.0;

        // java.util.Date
        Date date = new Date(epochMillis);
        double dFromDate = DateConversions.toDouble(date, null);
        assertEquals("Date conversion should yield epoch seconds as double",
                     epochSeconds, dFromDate, 0.0);

        // java.sql.Timestamp (includes nanoseconds, but toDouble should use the millisecond part)
        Timestamp ts = new Timestamp(epochMillis + 123L); // 2021‑06‑01T00:00:00.123Z
        double tsExpected = (epochMillis + 123L) / 1000.0;
        double dFromTimestamp = DateConversions.toDouble(ts, null);
        assertEquals("Timestamp conversion should yield epoch seconds as double",
                     tsExpected, dFromTimestamp, 0.0);

        // java.util.Calendar (UTC to avoid timezone drift)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMillis + 456L); // 2021‑06‑01T00:00:00.456Z
        double calExpected = (epochMillis + 456L) / 1000.0;
        double dFromCalendar = DateConversions.toDouble(cal, null);
        assertEquals("Calendar conversion should yield epoch seconds as double",
                     calExpected, dFromCalendar, 0.0);
    }
}
