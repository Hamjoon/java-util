package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link ZonedDateTimeConversions#toTimestamp(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toTimestamp_9_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange: a known instant with nanosecond precision
        long epochSecond = 1_609_459_200L; // 2021-01-01T00:00:00Z
        int nanoOfSecond = 123_456_789;
        Instant instant = Instant.ofEpochSecond(epochSecond, nanoOfSecond);
        ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, ZoneId.of("UTC"));

        // A mock Converter – the method under test should not interact with it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the ZonedDateTime to a Timestamp
        Timestamp ts = ZonedDateTimeConversions.toTimestamp(zdt, mockConverter);

        // Assert: the Timestamp represents the same point in time
        assertNotNull("Timestamp should not be null", ts);

        // Timestamp stores milliseconds, which includes the whole‑millisecond part of the nanoseconds
        long expectedMillis = epochSecond * 1_000L + (nanoOfSecond / 1_000_000);
        assertEquals("Milliseconds since epoch should match",
                expectedMillis, ts.getTime());

        // The nanosecond field should retain the full nanosecond precision
        assertEquals("Nanosecond fraction should match",
                nanoOfSecond, ts.getNanos());

        // Verify that the converter was never used
        Mockito.verifyNoInteractions(mockConverter);
    }
}
