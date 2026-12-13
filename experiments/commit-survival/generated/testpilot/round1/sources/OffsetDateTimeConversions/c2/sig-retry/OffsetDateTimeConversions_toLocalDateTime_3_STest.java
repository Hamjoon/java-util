package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetDateTimeConversions#toLocalDateTime(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toLocalDateTime_3_STest {

    @Test
    public void testToLocalDateTime() {
        // 1️⃣ Direct conversion from an OffsetDateTime instance
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2021, 5, 15,               // year, month, day
                10, 20, 30, 0,             // hour, minute, second, nano
                ZoneOffset.ofHours(-5));   // offset -05:00

        LocalDateTime resultFromOffset = OffsetDateTimeConversions.toLocalDateTime(offsetDateTime, null);
        assertEquals("LocalDateTime should be derived from the supplied OffsetDateTime",
                offsetDateTime.toLocalDateTime(), resultFromOffset);

        // 2️⃣ Conversion from a String representation using a mocked Converter
        String isoString = "2022-03-10T08:15:30+01:00";
        OffsetDateTime parsedOffset = OffsetDateTime.parse(isoString);

        // Mock a Converter that knows how to turn the String into an OffsetDateTime
        Converter mockConverter = Mockito.mock(Converter.class);
        // Note: Converter's signature is <T> T convert(Object source, Class<T> targetClass)
        Mockito.when(mockConverter.convert(isoString, OffsetDateTime.class)).thenReturn(parsedOffset);

        LocalDateTime resultFromString = OffsetDateTimeConversions.toLocalDateTime(isoString, mockConverter);
        assertEquals("LocalDateTime should be derived from the OffsetDateTime produced by the Converter",
                parsedOffset.toLocalDateTime(), resultFromString);

        // Verify that the mock was actually invoked with the correct arguments
        Mockito.verify(mockConverter).convert(isoString, OffsetDateTime.class);
    }
}
