package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.Date;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link Converter#convertToCalendar(Object)}.
 */
public class Converter_convertToCalendar_19_SBDTest {

    @Test
    public void testConvertToCalendar() {
        // 1. Null input should return null
        assertNull("Null input must produce null Calendar", Converter.convertToCalendar(null));

        // 2. java.util.Date conversion
        Date now = new Date();
        Calendar calFromDate = Converter.convertToCalendar(now);
        assertNotNull("Conversion from Date should not be null", calFromDate);
        assertEquals("Calendar time must match Date time", now.getTime(), calFromDate.getTimeInMillis());

        // 3. Long (epoch millis) conversion
        long epochMillis = System.currentTimeMillis();
        Calendar calFromLong = Converter.convertToCalendar(epochMillis);
        assertNotNull("Conversion from Long should not be null", calFromLong);
        assertEquals("Calendar time must match epoch millis", epochMillis, calFromLong.getTimeInMillis());

        // 4. LocalDateTime conversion (uses system default zone)
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 12, 30, 45);
        Calendar calFromLDT = Converter.convertToCalendar(ldt);
        assertNotNull("Conversion from LocalDateTime should not be null", calFromLDT);
        long expectedLdtMillis = ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        assertEquals("Calendar time must match LocalDateTime (system zone)", expectedLdtMillis, calFromLDT.getTimeInMillis());

        // 5. ZonedDateTime conversion (explicit zone)
        ZonedDateTime zdt = ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC"));
        Calendar calFromZoned = Converter.convertToCalendar(zdt);
        assertNotNull("Conversion from ZonedDateTime should not be null", calFromZoned);
        long expectedZdtMillis = zdt.toInstant().toEpochMilli();
        assertEquals("Calendar time must match ZonedDateTime (UTC)", expectedZdtMillis, calFromZoned.getTimeInMillis());
    }
}
