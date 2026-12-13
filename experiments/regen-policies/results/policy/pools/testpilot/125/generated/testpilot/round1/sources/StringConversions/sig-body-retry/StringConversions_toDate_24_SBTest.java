package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Date;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class StringConversions_toDate_24_SBTest {

    @Test
    public void testToDate() {
        // --------------------------------------------------------------
        // Arrange – a mock Converter that returns a non‑null ConverterOptions
        // --------------------------------------------------------------
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // The implementation uses the zone from the options when parsing strings.
        // Provide a sensible default (UTC) so that ISO‑8601 strings are parsed correctly.
        when(mockOptions.getZoneId()).thenReturn(ZoneOffset.UTC);

        // --------------------------------------------------------------
        // 1. Null input should return null
        // --------------------------------------------------------------
        assertNull("Null source must produce null", StringConversions.toDate(null, mockConverter));

        // --------------------------------------------------------------
        // 2. Passing a java.util.Date should return an equal Date (same instant)
        // --------------------------------------------------------------
        Date now = new Date();
        Date resultFromDate = StringConversions.toDate(now, mockConverter);
        assertNotNull("Result from Date should not be null", resultFromDate);
        assertEquals("Resulting Date should be equal to the original Date",
                     now.getTime(), resultFromDate.getTime());

        // --------------------------------------------------------------
        // 3. Passing a ZonedDateTime should be converted to a Date with the same instant
        // --------------------------------------------------------------
        ZonedDateTime zdt = ZonedDateTime.of(2023, 1, 1, 12, 30, 45, 0, ZoneOffset.UTC);
        Date expectedFromZdt = Date.from(zdt.toInstant());
        Date resultFromZdt = StringConversions.toDate(zdt, mockConverter);
        assertNotNull("Result from ZonedDateTime should not be null", resultFromZdt);
        assertEquals("Date from ZonedDateTime must match expected instant",
                     expectedFromZdt.getTime(), resultFromZdt.getTime());

        // --------------------------------------------------------------
        // 4. Passing an ISO‑8601 string should be parsed to the same instant as the ZonedDateTime above
        // --------------------------------------------------------------
        String isoString = "2023-01-01T12:30:45Z";
        Date resultFromString = StringConversions.toDate(isoString, mockConverter);
        assertNotNull("Result from ISO string should not be null", resultFromString);
        assertEquals("Date parsed from ISO string must match expected instant",
                     expectedFromZdt.getTime(), resultFromString.getTime());

        // --------------------------------------------------------------
        // 5. Passing an unparsable string should yield null (graceful failure)
        // --------------------------------------------------------------
        String badString = "not-a-date";
        assertNull("Unparsable string should produce null", StringConversions.toDate(badString, mockConverter));
    }
}
