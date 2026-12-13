package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toLocalDateTime_4_STest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – a real Converter instance (the library’s default conversion engine)
        Converter converter = new Converter(new ConverterOptions());

        // -----------------------------------------------------------------
        // 1. Convert a ZonedDateTime – the result should be its LocalDateTime part
        // -----------------------------------------------------------------
        ZonedDateTime zoned = ZonedDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneId.of("UTC"));         // zone
        LocalDateTime expectedFromZoned = zoned.toLocalDateTime();

        LocalDateTime actualFromZoned = ZonedDateTimeConversions.toLocalDateTime(zoned, converter);
        assertEquals("Conversion from ZonedDateTime should drop the zone information",
                expectedFromZoned, actualFromZoned);

        // -----------------------------------------------------------------
        // 2. Convert an ISO‑8601 string – the method should parse it to LocalDateTime
        // -----------------------------------------------------------------
        String isoString = "2023-05-10T15:30:45.123456789";
        LocalDateTime expectedFromString = LocalDateTime.parse(isoString);

        LocalDateTime actualFromString = ZonedDateTimeConversions.toLocalDateTime(isoString, converter);
        assertEquals("Conversion from ISO‑8601 string should produce the same LocalDateTime",
                expectedFromString, actualFromString);
    }
}
