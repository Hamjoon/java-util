package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class Converter_convertToCalendar_18_STest {

    @Test
    public void testConvertToCalendar() {
        // 1. Convert from java.util.Date
        Date now = new Date();
        Calendar calFromDate = Converter.convertToCalendar(now);
        assertNotNull("Conversion from Date should not be null", calFromDate);
        assertEquals("Calendar time should match Date time", now.getTime(), calFromDate.getTimeInMillis());

        // 2. Convert from java.time.Instant (via java.util.Date internally)
        Instant instant = Instant.now();
        Calendar calFromInstant = Converter.convertToCalendar(Date.from(instant));
        assertNotNull("Conversion from Instant (as Date) should not be null", calFromInstant);
        assertEquals("Calendar time should match Instant time", instant.toEpochMilli(), calFromInstant.getTimeInMillis());

        // 3. Convert from a long representing epoch milliseconds
        long epochMillis = System.currentTimeMillis();
        Calendar calFromLong = Converter.convertToCalendar(epochMillis);
        assertNotNull("Conversion from long epoch millis should not be null", calFromLong);
        assertEquals("Calendar time should match epoch millis", epochMillis, calFromLong.getTimeInMillis());

        // 4. Convert from an existing Calendar (should preserve the same instant)
        Calendar originalCal = Calendar.getInstance();
        originalCal.setTimeInMillis(epochMillis);
        Calendar calFromCalendar = Converter.convertToCalendar(originalCal);
        assertNotNull("Conversion from Calendar should not be null", calFromCalendar);
        assertEquals("Converted Calendar should have same time as original", originalCal.getTimeInMillis(),
                calFromCalendar.getTimeInMillis());

        // 5. Convert from a java.time.ZonedDateTime (via its epoch millis)
        ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, ZoneId.systemDefault());
        Calendar calFromZdt = Converter.convertToCalendar(Date.from(zdt.toInstant()));
        assertNotNull("Conversion from ZonedDateTime (as Date) should not be null", calFromZdt);
        assertEquals("Calendar time should match ZonedDateTime time", zdt.toInstant().toEpochMilli(),
                calFromZdt.getTimeInMillis());

        // 6. Convert from null (should return null)
        assertNull("Conversion of null should return null", Converter.convertToCalendar(null));
    }
}
