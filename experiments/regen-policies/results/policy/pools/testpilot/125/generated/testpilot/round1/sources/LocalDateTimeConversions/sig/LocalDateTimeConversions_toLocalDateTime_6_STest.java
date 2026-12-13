package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;

public class LocalDateTimeConversions_toLocalDateTime_6_STest {

    @Test
    public void testToLocalDateTime() {
        // 1. Direct LocalDateTime instance should be returned unchanged (no conversion needed)
        LocalDateTime original = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
        LocalDateTime fromLocalDateTime = LocalDateTimeConversions.toLocalDateTime(original, null);
        assertSame("When the source is already a LocalDateTime it should be returned as‑is", original, fromLocalDateTime);

        // 2. Conversion from java.util.Date using a supplied Converter
        Date epoch = new Date(0L); // 1970‑01‑01T00:00:00Z
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalDateTime expectedFromDate = LocalDateTime.ofEpochSecond(0L, 0, ZoneOffset.UTC);
        Mockito.when(mockConverter.convert(epoch, LocalDateTime.class)).thenReturn(expectedFromDate);

        LocalDateTime fromDate = LocalDateTimeConversions.toLocalDateTime(epoch, mockConverter);
        assertEquals("Converter should be used to turn a Date into a LocalDateTime", expectedFromDate, fromDate);
        Mockito.verify(mockConverter).convert(epoch, LocalDateTime.class);

        // 3. Conversion from an ISO‑8601 String without a Converter (method should parse it itself)
        String isoString = "2023-05-10T15:30:45";
        LocalDateTime fromString = LocalDateTimeConversions.toLocalDateTime(isoString, null);
        assertEquals("ISO‑8601 string should be parsed into the correct LocalDateTime",
                LocalDateTime.parse(isoString), fromString);
    }
}
