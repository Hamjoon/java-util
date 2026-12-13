package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.Date;

public class LocalDateTimeConversions_toLocalDateTime_6_STest {

    @Test
    public void testToLocalDateTime() {
        // -----------------------------------------------------------------
        // 1. Direct LocalDateTime instance should be returned unchanged.
        // -----------------------------------------------------------------
        LocalDateTime original = LocalDateTime.of(2023, 5, 10, 15, 30, 45);

        // a mock Converter that safely returns a non‑null options map
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(Collections.emptyMap());

        LocalDateTime fromLocalDateTime = LocalDateTimeConversions.toLocalDateTime(original, mockConverter);
        assertSame("When the source is already a LocalDateTime it should be returned as‑is",
                original, fromLocalDateTime);

        // -----------------------------------------------------------------
        // 2. Conversion from java.util.Date using a supplied Converter.
        // -----------------------------------------------------------------
        Date epoch = new Date(0L); // 1970‑01‑01T00:00:00Z
        LocalDateTime expectedFromDate = LocalDateTime.ofEpochSecond(0L, 0, ZoneOffset.UTC);
        Mockito.when(mockConverter.convert(epoch, LocalDateTime.class)).thenReturn(expectedFromDate);

        LocalDateTime fromDate = LocalDateTimeConversions.toLocalDateTime(epoch, mockConverter);
        assertEquals("Converter should be used to turn a Date into a LocalDateTime",
                expectedFromDate, fromDate);
        Mockito.verify(mockConverter).convert(epoch, LocalDateTime.class);

        // -----------------------------------------------------------------
        // 3. Conversion from an ISO‑8601 String without a Converter (method parses it itself).
        // -----------------------------------------------------------------
        String isoString = "2023-05-10T15:30:45";

        // No need to stub any conversion for the string – the method parses it.
        LocalDateTime fromString = LocalDateTimeConversions.toLocalDateTime(isoString, mockConverter);
        assertEquals("ISO‑8601 string should be parsed into the correct LocalDateTime",
                LocalDateTime.parse(isoString), fromString);
    }
}
