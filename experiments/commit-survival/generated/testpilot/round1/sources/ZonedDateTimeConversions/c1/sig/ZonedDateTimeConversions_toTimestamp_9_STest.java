package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.sql.Timestamp;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.Instant;
import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toTimestamp_9_STest {

    @Test
    public void testToTimestamp() {
        // Arrange – a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 34, 56, 0, ZoneId.of("UTC"));
        long expectedMillis = zdt.toInstant().toEpochMilli();

        // A mock Converter – the conversion logic does not depend on it for these inputs
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        // Act – convert the ZonedDateTime
        Timestamp tsFromZdt = ZonedDateTimeConversions.toTimestamp(zdt, mockConverter);

        // Assert – the Timestamp reflects the same instant as the ZonedDateTime
        assertNotNull("Timestamp should not be null", tsFromZdt);
        assertEquals("Timestamp millis should match ZonedDateTime instant", expectedMillis, tsFromZdt.getTime());

        // -----------------------------------------------------------------
        // Additional checks inside the same test method (allowed by the task)

        // 1. Converting a java.util.Date should yield an equivalent Timestamp
        java.util.Date date = new java.util.Date(expectedMillis);
        Timestamp tsFromDate = ZonedDateTimeConversions.toTimestamp(date, mockConverter);
        assertEquals("Timestamp from Date should have same millis", expectedMillis, tsFromDate.getTime());

        // 2. Converting a java.sql.Timestamp should return an equal Timestamp (not necessarily the same instance)
        Timestamp originalTs = new Timestamp(expectedMillis);
        Timestamp tsFromTimestamp = ZonedDateTimeConversions.toTimestamp(originalTs, mockConverter);
        assertEquals("Timestamp from Timestamp should preserve millis", expectedMillis, tsFromTimestamp.getTime());

        // 3. Converting an ISO‑8601 string representation should also work
        String isoString = zdt.toInstant().toString(); // e.g., "2023-05-10T12:34:56Z"
        Timestamp tsFromString = ZonedDateTimeConversions.toTimestamp(isoString, mockConverter);
        assertEquals("Timestamp from ISO‑8601 string should match", expectedMillis, tsFromString.getTime());
    }
}
