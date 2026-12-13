package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link MapConversions#toZonedDateTime(Object, Converter)}.
 */
public class MapConversions_toZonedDateTime_29_STest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – a mock Converter (the implementation under test does not use it for the
        // types we are exercising, but the method signature requires it)
        Converter converter = Mockito.mock(Converter.class);

        // ---- 1. Convert a java.util.Date ---------------------------------------
        Date epoch = new Date(0L); // 1970‑01‑01T00:00:00Z
        ZonedDateTime expectedFromDate = ZonedDateTime.ofInstant(epoch.toInstant(), ZoneId.systemDefault());

        ZonedDateTime actualFromDate = MapConversions.toZonedDateTime(epoch, converter);

        assertEquals("Conversion from java.util.Date should preserve the instant and use the system default zone",
                expectedFromDate, actualFromDate);

        // ---- 2. Convert an ISO‑8601 String with an explicit offset ---------------
        String isoString = "2023-08-15T12:34:56+02:00";
        ZonedDateTime expectedFromString = ZonedDateTime.parse(isoString);
        ZonedDateTime actualFromString = MapConversions.toZonedDateTime(isoString, converter);

        assertEquals("Conversion from ISO‑8601 string should produce the exact ZonedDateTime",
                expectedFromString, actualFromString);
    }
}
