package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toTimestamp_10_STest {

    @Test
    public void testToTimestamp() {
        // Arrange – a known OffsetDateTime in UTC
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                12, 34, 56,                // hour, minute, second
                123_456_789,               // nanosecond fraction
                ZoneOffset.UTC);

        // Pre‑compute the expected values while odt is definitely non‑null
        long   expectedEpochMilli = odt.toInstant().toEpochMilli();
        int    expectedNanos      = odt.getNano();

        // A mock Converter – the method under test does not depend on its behaviour
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the OffsetDateTime to a java.sql.Timestamp
        Timestamp ts = OffsetDateTimeConversions.toTimestamp(odt, mockConverter);

        // Assert – the Timestamp reflects the same instant and nanosecond precision
        assertNotNull("Timestamp should not be null for a non‑null OffsetDateTime", ts);
        assertEquals("Epoch milliseconds must match", expectedEpochMilli, ts.getTime());
        assertEquals("Nanosecond fraction must be preserved", expectedNanos, ts.getNanos());

        // Also verify that a null source yields a null result
        Timestamp nullTs = OffsetDateTimeConversions.toTimestamp(null, mockConverter);
        assertNull("Timestamp should be null when source object is null", nullTs);
    }
}
