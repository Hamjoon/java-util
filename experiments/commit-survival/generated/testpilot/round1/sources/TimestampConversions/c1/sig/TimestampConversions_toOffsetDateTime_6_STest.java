package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.sql.Timestamp;

/**
 * Tests for {@link TimestampConversions#toOffsetDateTime(Object, Converter)}.
 */
public class TimestampConversions_toOffsetDateTime_6_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        OffsetDateTime expected = OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);

        // Act & Assert – conversion from an Instant
        OffsetDateTime fromInstant = TimestampConversions.toOffsetDateTime(instant, mockConverter);
        assertEquals("Conversion from Instant should produce the expected OffsetDateTime", expected, fromInstant);

        // Act & Assert – conversion from a java.sql.Timestamp
        Timestamp sqlTimestamp = Timestamp.from(instant);
        OffsetDateTime fromTimestamp = TimestampConversions.toOffsetDateTime(sqlTimestamp, mockConverter);
        assertEquals("Conversion from java.sql.Timestamp should produce the expected OffsetDateTime", expected, fromTimestamp);

        // Verify that the mock Converter was never invoked (the method should handle these types directly)
        Mockito.verifyNoInteractions(mockConverter);
    }
}
