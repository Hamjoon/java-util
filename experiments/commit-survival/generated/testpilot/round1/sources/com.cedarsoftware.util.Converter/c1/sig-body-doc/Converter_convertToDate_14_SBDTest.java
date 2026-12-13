package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Date;
import java.util.Calendar;
import java.sql.Timestamp;
import java.time.Instant;

/**
 * Tests for {@link Converter#convertToDate(Object)}.
 */
public class Converter_convertToDate_14_SBDTest {

    @Test
    public void testConvertToDate() {
        // 1. null input should return null
        assertNull("null input must return null", Converter.convertToDate(null));

        // 2. Passing a java.util.Date should return an equal Date (the same instance is acceptable)
        Date now = new Date();
        Date fromDate = Converter.convertToDate(now);
        assertNotNull("conversion of Date should not be null", fromDate);
        assertEquals("conversion of Date should be equal to original", now, fromDate);

        // 3. java.sql.Timestamp should be converted to a Date with the same epoch millis
        Timestamp ts = new Timestamp(now.getTime() + 1234L);
        Date fromTimestamp = Converter.convertToDate(ts);
        assertNotNull("conversion of Timestamp should not be null", fromTimestamp);
        assertEquals("Timestamp conversion should preserve epoch millis",
                new Date(ts.getTime()), fromTimestamp);

        // 4. Long (epoch milliseconds) should be converted correctly
        Long epochMillis = now.getTime();
        Date fromLong = Converter.convertToDate(epochMillis);
        assertNotNull("conversion of Long should not be null", fromLong);
        assertEquals("Long conversion should produce correct Date",
                new Date(epochMillis.longValue()), fromLong);

        // 5. ISO‑8601 String should be parsed to the correct instant
        String iso = "2023-01-15T12:34:56.000Z";
        Date fromString = Converter.convertToDate(iso);
        assertNotNull("conversion of ISO‑8601 String should not be null", fromString);
        Date expectedFromString = Date.from(Instant.parse(iso));
        assertEquals("String conversion should match expected instant", expectedFromString, fromString);

        // 6. Calendar instance should be converted to the same point in time
        Calendar cal = Calendar.getInstance();
        cal.setTime(now);
        Date fromCalendar = Converter.convertToDate(cal);
        assertNotNull("conversion of Calendar should not be null", fromCalendar);
        assertEquals("Calendar conversion should preserve the same instant", now, fromCalendar);
    }
}
