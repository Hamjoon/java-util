package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toTimestamp_9_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange: a known instant (2021-01-01T00:00:00Z) and a ZonedDateTime in UTC
        Instant instant = Instant.ofEpochSecond(1609459200L); // 2021-01-01 00:00:00 UTC
        ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, ZoneId.of("UTC"));

        // A mock Converter – the method does not use it, but we provide one to satisfy the signature
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        // Act: convert the ZonedDateTime to a java.sql.Timestamp
        Timestamp ts = ZonedDateTimeConversions.toTimestamp(zdt, mockConverter);

        // Assert: the Timestamp represents the same instant as the original ZonedDateTime
        assertNotNull("Timestamp should not be null", ts);
        assertEquals("Timestamp epoch millis should match ZonedDateTime instant",
                instant.toEpochMilli(), ts.getTime());
        assertEquals("Timestamp's instant should equal the original ZonedDateTime instant",
                instant, ts.toInstant());
    }
}
