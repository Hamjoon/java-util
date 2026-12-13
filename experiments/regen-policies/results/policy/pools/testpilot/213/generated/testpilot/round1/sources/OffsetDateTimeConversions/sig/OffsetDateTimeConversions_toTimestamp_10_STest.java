package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.mockito.Mockito;

public class OffsetDateTimeConversions_toTimestamp_10_STest {

    @Test
    public void testToTimestamp() {
        // Arrange – a known OffsetDateTime in UTC
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                12, 34, 56,                // hour, minute, second
                123_456_789,               // nanosecond fraction
                ZoneOffset.UTC);

        // A mock Converter – the method under test does not depend on its behaviour
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the OffsetDateTime to a java.sql.Timestamp
        Timestamp ts = OffsetDateTimeConversions.toTimestamp(odt, mockConverter);

        // Assert – the Timestamp reflects the same instant and nanosecond precision
        assertNotNull("Timestamp should not be null for a non‑null OffsetDateTime", ts);
        assertEquals("Epoch milliseconds must match",
                odt.toInstant().toEpochMilli(),
                ts.getTime());
        assertEquals("Nanosecond fraction must be preserved",
                odt.getNano(),
                ts.getNanos());

        // Also verify that a null source yields a null result
        Timestamp nullTs = OffsetDateTimeConversions.toTimestamp(null, mockConverter);
        assertNull("Timestamp should be null when source object is null", nullTs);
    }
}
