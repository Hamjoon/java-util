package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toZonedDateTime(Object, Converter)}.
 */
public class StringConversions_toZonedDateTime_33_STest {

    @Test
    public void testToZonedDateTime() {
        // --------------------------------------------------------------------
        // 1. Prepare a mock Converter that returns a non‑null ConverterOptions
        //    with a sensible ZoneId (system default).  The conversion logic
        //    inside StringConversions accesses converter.getOptions().getZoneId(),
        //    so we must avoid a NullPointerException.
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions options = new ConverterOptions();
        options.setZoneId(ZoneId.systemDefault());
        Mockito.when(mockConverter.getOptions()).thenReturn(options);

        // --------------------------------------------------------------------
        // 2. Convert an ISO‑8601 ZonedDateTime string.
        // --------------------------------------------------------------------
        String isoString = "2023-08-15T12:34:56+02:00[Europe/Paris]";
        ZonedDateTime fromString = StringConversions.toZonedDateTime(isoString, mockConverter);
        assertEquals("String conversion should produce the exact ZonedDateTime",
                ZonedDateTime.parse(isoString), fromString);

        // --------------------------------------------------------------------
        // 3. Convert a Long representing epoch milliseconds.
        // --------------------------------------------------------------------
        Long epochMillis = 0L; // the epoch instant
        ZonedDateTime fromLong = StringConversions.toZonedDateTime(epochMillis, mockConverter);
        ZonedDateTime expectedFromLong = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMillis),
                ZoneId.systemDefault());
        assertEquals("Long epoch‑millis conversion should match system default zone",
                expectedFromLong, fromLong);

        // --------------------------------------------------------------------
        // 4. Convert a java.util.Date instance.
        // --------------------------------------------------------------------
        Date date = new Date(1_234_567L); // arbitrary instant
        ZonedDateTime fromDate = StringConversions.toZonedDateTime(date, mockConverter);
        ZonedDateTime expectedFromDate = ZonedDateTime.ofInstant(date.toInstant(),
                ZoneId.systemDefault());
        assertEquals("Date conversion should preserve the instant in the system default zone",
                expectedFromDate, fromDate);
    }
}
