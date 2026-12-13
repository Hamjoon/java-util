package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link ZonedDateTimeConversions#toTimestamp(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toTimestamp_9_STest {

    @Test
    public void testToTimestamp() {
        // -------------------------------------------------
        // 1. Convert a ZonedDateTime (UTC) to Timestamp
        // -------------------------------------------------
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 1, 1,               // year, month, day
                12, 34, 56, 789_000_000, // hour, minute, second, nanosecond
                ZoneId.of("UTC"));
        Converter mockConverter = Mockito.mock(Converter.class);
        Timestamp tsFromZdt = ZonedDateTimeConversions.toTimestamp(zdt, mockConverter);
        // Expected Timestamp is built from the same instant
        Timestamp expectedTs = Timestamp.from(zdt.toInstant());
        assertEquals("Timestamp from ZonedDateTime should match the instant", expectedTs, tsFromZdt);

        // -------------------------------------------------
        // 2. Convert a Long representing epoch milliseconds
        // -------------------------------------------------
        Long epochMillis = zdt.toInstant().toEpochMilli();
        Timestamp tsFromLong = ZonedDateTimeConversions.toTimestamp(epochMillis, mockConverter);
        assertEquals("Timestamp from epoch millis should match", new Timestamp(epochMillis), tsFromLong);

        // -------------------------------------------------
        // 3. Convert a java.util.Date (which internally holds epoch millis)
        // -------------------------------------------------
        java.util.Date date = new java.util.Date(epochMillis);
        Timestamp tsFromDate = ZonedDateTimeConversions.toTimestamp(date, mockConverter);
        assertEquals("Timestamp from java.util.Date should match", new Timestamp(date.getTime()), tsFromDate);

        // -------------------------------------------------
        // 4. Null input should return null
        // -------------------------------------------------
        assertNull("Null input must produce null output", ZonedDateTimeConversions.toTimestamp(null, mockConverter));
    }
}
