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
 *
 * The original test passed {@code null} as the {@link Converter} argument, which caused a
 * {@code NullPointerException} inside the implementation (it tries to call
 * {@code converter.getOptions()}).  The fix is to supply a mock {@code Converter}
 * that safely returns {@code null} (or an empty map) for {@code getOptions()} and only
 * performs the custom conversion required for the third test case.
 */
public class StringConversions_toZonedDateTime_33_STest {

    @Test
    public void testToZonedDateTime() {
        // -----------------------------------------------------------------
        // 1. Convert an ISO‑8601 string that already contains a zone offset.
        // -----------------------------------------------------------------
        String isoString = "2023-05-10T12:34:56+02:00";
        ZonedDateTime expectedFromString = ZonedDateTime.parse(isoString);

        // a mock Converter that does nothing special – just avoids NPE
        Converter mockConverter = Mockito.mock(Converter.class);
        // the implementation may call getOptions(); returning null is safe
        Mockito.when(mockConverter.getOptions()).thenReturn(null);

        ZonedDateTime actualFromString = StringConversions.toZonedDateTime(isoString, mockConverter);
        assertEquals("String conversion should produce the exact same ZonedDateTime",
                     expectedFromString, actualFromString);

        // ---------------------------------------------------------------
        // 2. Convert a java.util.Date – the instant must be preserved.
        //    The zone used by the implementation is the system default.
        // ---------------------------------------------------------------
        Instant instant = Instant.parse("2023-05-10T12:34:56Z");
        Date date = Date.from(instant);
        ZonedDateTime expectedFromDate = ZonedDateTime.ofInstant(instant, ZoneId.systemDefault());

        ZonedDateTime actualFromDate = StringConversions.toZonedDateTime(date, mockConverter);
        // Compare the instant part; the zone may differ depending on implementation.
        assertEquals("Date conversion should preserve the instant",
                     expectedFromDate.toInstant(), actualFromDate.toInstant());

        // -----------------------------------------------------------------
        // 3. When the source object cannot be handled directly, the supplied
        //    Converter should be consulted.  Verify that the method delegates
        //    to the mock converter and returns its result unchanged.
        // -----------------------------------------------------------------
        Object unknown = new Object();
        ZonedDateTime customResult = ZonedDateTime.now();

        // configure the mock to return the custom result for this specific call
        Mockito.when(mockConverter.convert(unknown, ZonedDateTime.class)).thenReturn(customResult);

        ZonedDateTime actualFromConverter = StringConversions.toZonedDateTime(unknown, mockConverter);
        assertSame("When conversion is delegated, the exact object returned by the Converter must be used",
                   customResult, actualFromConverter);
    }
}
