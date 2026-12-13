package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZonedDateTime;

/**
 * Tests for {@link OffsetDateTimeConversions#toZonedDateTime(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toZonedDateTime_10_STest {

    @Test
    public void testToZonedDateTime() {
        // -----------------------------------------------------------------
        // 1. Direct conversion when the source object is already an OffsetDateTime.
        // -----------------------------------------------------------------
        // Use a mock Converter even though it will not be consulted for this path.
        Converter mockConverter = Mockito.mock(Converter.class);

        OffsetDateTime sourceOffset = OffsetDateTime.parse("2023-03-15T10:15:30+01:00");
        ZonedDateTime directResult = OffsetDateTimeConversions.toZonedDateTime(sourceOffset, mockConverter);

        // The resulting ZonedDateTime must represent the same instant and have the same offset.
        assertEquals("Instant should be preserved", sourceOffset.toInstant(), directResult.toInstant());
        assertEquals("Offset should be preserved", sourceOffset.getOffset(), directResult.getOffset());

        // -----------------------------------------------------------------
        // 2. Conversion when the source object is a String and a Converter is supplied.
        // -----------------------------------------------------------------
        // Prepare a mock Converter that knows how to turn the ISO‑8601 string into an OffsetDateTime.
        String isoString = "2022-12-31T23:59:59-05:00";
        OffsetDateTime parsedOffset = OffsetDateTime.parse(isoString);

        // Define the mock behaviour.
        Mockito.when(mockConverter.convert(isoString, OffsetDateTime.class)).thenReturn(parsedOffset);

        // Invoke the method under test.
        ZonedDateTime stringResult = OffsetDateTimeConversions.toZonedDateTime(isoString, mockConverter);

        // Verify that the conversion used the mock and that the resulting ZonedDateTime matches the parsed value.
        assertEquals("Instant should match the parsed OffsetDateTime", parsedOffset.toInstant(), stringResult.toInstant());
        assertEquals("Offset should match the parsed OffsetDateTime", parsedOffset.getOffset(), stringResult.getOffset());

        // Ensure the mock was actually called with the expected arguments.
        Mockito.verify(mockConverter).convert(isoString, OffsetDateTime.class);
    }
}
