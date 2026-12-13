package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.sql.Timestamp;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.Instant;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ZonedDateTimeConversions_toTimestamp_9_STest {

    @Test
    public void testToTimestamp() {
        // --------------------------------------------------------------
        // 1. Convert a ZonedDateTime (the happy‑path case)
        // --------------------------------------------------------------
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 34, 56, 0, ZoneId.of("UTC"));
        long expectedMillis = zdt.toInstant().toEpochMilli();

        Converter mockConverter = mock(Converter.class);

        Timestamp tsFromZdt = ZonedDateTimeConversions.toTimestamp(zdt, mockConverter);
        assertNotNull("Timestamp should not be null", tsFromZdt);
        assertEquals("Timestamp millis should match ZonedDateTime instant",
                     expectedMillis, tsFromZdt.getTime());

        // --------------------------------------------------------------
        // 2. Convert a java.util.Date – the API only accepts ZonedDateTime,
        //    so we first turn the Date into a ZonedDateTime.
        // --------------------------------------------------------------
        java.util.Date date = new java.util.Date(expectedMillis);
        ZonedDateTime zdtFromDate = date.toInstant().atZone(ZoneId.of("UTC"));
        Timestamp tsFromDate = ZonedDateTimeConversions.toTimestamp(zdtFromDate, mockConverter);
        assertEquals("Timestamp from Date should have same millis",
                     expectedMillis, tsFromDate.getTime());

        // --------------------------------------------------------------
        // 3. Convert a java.sql.Timestamp – again we map it to a ZonedDateTime.
        // --------------------------------------------------------------
        Timestamp originalTs = new Timestamp(expectedMillis);
        ZonedDateTime zdtFromTs = originalTs.toInstant().atZone(ZoneId.of("UTC"));
        Timestamp tsFromTimestamp = ZonedDateTimeConversions.toTimestamp(zdtFromTs, mockConverter);
        assertEquals("Timestamp from Timestamp should preserve millis",
                     expectedMillis, tsFromTimestamp.getTime());

        // --------------------------------------------------------------
        // 4. Convert an ISO‑8601 string – parse it to a ZonedDateTime first.
        // --------------------------------------------------------------
        String isoString = zdt.toInstant().toString(); // "2023-05-10T12:34:56Z"
        ZonedDateTime zdtFromString = ZonedDateTime.parse(isoString);
        Timestamp tsFromString = ZonedDateTimeConversions.toTimestamp(zdtFromString, mockConverter);
        assertEquals("Timestamp from ISO‑8601 string should match",
                     expectedMillis, tsFromString.getTime());
    }
}
