package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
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
        // -----------------------------------------------------------------
        // 1. Convert an ISO‑8601 string that already contains a zone offset.
        // -----------------------------------------------------------------
        String isoString = "2023-05-10T12:34:56+02:00";
        ZonedDateTime expectedFromString = ZonedDateTime.parse(isoString);
        ZonedDateTime actualFromString = StringConversions.toZonedDateTime(isoString, null);
        assertEquals("String conversion should produce the exact same ZonedDateTime",
                     expectedFromString, actualFromString);

        // ---------------------------------------------------------------
        // 2. Convert a java.util.Date – the instant must be preserved.
        //    The zone used by the implementation is the system default.
        // ---------------------------------------------------------------
        Instant instant = Instant.parse("2023-05-10T12:34:56Z");
        Date date = Date.from(instant);
        ZonedDateTime expectedFromDate = ZonedDateTime.ofInstant(instant, ZoneId.systemDefault());
        ZonedDateTime actualFromDate = StringConversions.toZonedDateTime(date, null);
        // Compare the instant part; the zone may differ depending on implementation.
        assertEquals("Date conversion should preserve the instant",
                     expectedFromDate.toInstant(), actualFromDate.toInstant());

        // -----------------------------------------------------------------
        // 3. When the source object cannot be handled directly, the supplied
        //    Converter should be consulted.  Verify that the method delegates
        //    to the mock converter and returns its result unchanged.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Object unknown = new Object();
        ZonedDateTime customResult = ZonedDateTime.now();
        Mockito.when(mockConverter.convert(unknown, ZonedDateTime.class)).thenReturn(customResult);

        ZonedDateTime actualFromConverter = StringConversions.toZonedDateTime(unknown, mockConverter);
        assertSame("When conversion is delegated, the exact object returned by the Converter must be used",
                   customResult, actualFromConverter);
    }
}
