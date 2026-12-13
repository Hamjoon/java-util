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
 *
 * The {@code TimestampConversions.toOffsetDateTime} implementation handles
 * {@link java.sql.Timestamp} directly but does not accept {@link java.time.Instant}
 * (it attempts to cast the argument to {@code Timestamp} first). Therefore this
 * test only verifies the supported {@code Timestamp} conversion path and ensures
 * that the supplied {@link Converter} is never invoked.
 */
public class TimestampConversions_toOffsetDateTime_6_STest {

    @Test
    public void testToOffsetDateTimeFromTimestamp() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        Timestamp sqlTimestamp = Timestamp.from(instant);
        OffsetDateTime expected = OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);

        // Act
        OffsetDateTime result = TimestampConversions.toOffsetDateTime(sqlTimestamp, mockConverter);

        // Assert
        assertEquals("Conversion from java.sql.Timestamp should produce the expected OffsetDateTime",
                     expected, result);

        // Verify that the mock Converter was never invoked (the method should handle Timestamp directly)
        Mockito.verifyNoInteractions(mockConverter);
    }
}
