package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link LocalDateTimeConversions#toZonedDateTime(Object, Converter)}.
 */
public class LocalDateTimeConversions_toZonedDateTime_1_STest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – a mock Converter that will return a known ZonedDateTime for any non‑ZonedDateTime input
        ZonedDateTime expected = ZonedDateTime.of(2022, 5, 10, 12, 30, 0, 0, ZoneId.of("UTC"));
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(expected);

        // 1️⃣ When the source object is already a ZonedDateTime, the method should return it unchanged
        ZonedDateTime sourceZdt = ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneId.of("America/New_York"));
        ZonedDateTime resultFromZdt = LocalDateTimeConversions.toZonedDateTime(sourceZdt, mockConverter);
        assertSame("Should return the original ZonedDateTime instance when input is ZonedDateTime", sourceZdt, resultFromZdt);
        // Verify that the converter was NOT invoked for this case
        Mockito.verify(mockConverter, Mockito.never()).convert(Mockito.any(), Mockito.any());

        // 2️⃣ When the source object is NOT a ZonedDateTime, the method should delegate to the Converter
        String sourceString = "2022-05-10T12:30:00Z"; // value is irrelevant – mock will supply the result
        ZonedDateTime resultFromString = LocalDateTimeConversions.toZonedDateTime(sourceString, mockConverter);
        assertEquals("Should return the ZonedDateTime supplied by the mock Converter", expected, resultFromString);
        // Verify that the converter was called exactly once with the given string and target type
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(sourceString, ZonedDateTime.class);
    }
}
