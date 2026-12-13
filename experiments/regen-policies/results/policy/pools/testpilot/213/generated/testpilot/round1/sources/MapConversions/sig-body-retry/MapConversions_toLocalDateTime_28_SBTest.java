package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link MapConversions#toLocalDateTime(Object, Converter)}.
 */
public class MapConversions_toLocalDateTime_28_SBTest {

    @Test
    public void testToLocalDateTime() {
        // The library's Converter is used for any nested conversion work.
        Converter converter = new Converter(new ConverterOptions());

        // -----------------------------------------------------------------
        // 1. Convert from java.util.Date
        // -----------------------------------------------------------------
        // 2023‑03‑15T12:30:45Z (UTC) → system default zone LocalDateTime
        Date date = Date.from(Instant.parse("2023-03-15T12:30:45Z"));
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        LocalDateTime actualFromDate = MapConversions.toLocalDateTime(date, converter);
        assertEquals("Conversion from Date failed", expectedFromDate, actualFromDate);

        // -----------------------------------------------------------------
        // 2. Convert from ISO‑8601 String
        // -----------------------------------------------------------------
        String isoString = "2023-04-01T10:20:30";
        LocalDateTime expectedFromString = LocalDateTime.parse(isoString);
        LocalDateTime actualFromString = MapConversions.toLocalDateTime(isoString, converter);
        assertEquals("Conversion from String failed", expectedFromString, actualFromString);

        // -----------------------------------------------------------------
        // 3. Convert from epoch milliseconds (Long)
        // -----------------------------------------------------------------
        long epochMilli = 1672531199000L; // 2023‑01‑01T00:59:59.000Z
        LocalDateTime expectedFromLong = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), ZoneId.systemDefault());
        LocalDateTime actualFromLong = MapConversions.toLocalDateTime(epochMilli, converter);
        assertEquals("Conversion from Long (epoch millis) failed", expectedFromLong, actualFromLong);
    }
}
