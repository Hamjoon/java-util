package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.OffsetDateTime;
import java.time.Instant;
import java.time.ZoneOffset;

/**
 * Tests for {@link NumberConversions#toOffsetDateTime(Object, Converter)}.
 */
public class NumberConversions_toOffsetDateTime_36_STest {

    @Test
    public void testToOffsetDateTimeFromString() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Input is a String that can be parsed as an OffsetDateTime.
        String isoString = "2024-02-29T23:59:59-05:00";
        OffsetDateTime expected = OffsetDateTime.parse(isoString);

        // Act
        OffsetDateTime fromString = NumberConversions.toOffsetDateTime(isoString, mockConverter);

        // Assert
        assertEquals("String ISO‑8601 representation should be parsed to the correct OffsetDateTime",
                     expected, fromString);
    }

    @Test
    public void testToOffsetDateTimeFromNumber() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Input is a Number representing epoch seconds.
        // 2023-01-01T12:34:56+02:00 == 2023-01-01T10:34:56Z
        // Epoch seconds for 2023-01-01T10:34:56Z = 1672569296L
        Number epochSeconds = 1672569296L;
        OffsetDateTime expected = OffsetDateTime.ofInstant(Instant.ofEpochSecond(epochSeconds.longValue()),
                                                            ZoneOffset.UTC);

        // Act
        OffsetDateTime fromNumber = NumberConversions.toOffsetDateTime(epochSeconds, mockConverter);

        // Assert
        assertEquals("Number epoch seconds should be converted to the correct OffsetDateTime",
                     expected, fromNumber);
    }
}
