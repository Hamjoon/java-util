package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.util.Date;

import static org.junit.Assert.*;

public class StringConversions_toOffsetDateTime_36_STest {

    @Test
    public void testToOffsetDateTime() {
        // -----------------------------------------------------------------
        // Create a mock Converter that safely handles calls made by the
        // implementation of StringConversions.toOffsetDateTime.  The mock
        // returns null for getOptions() (the method that caused the NPE) and
        // will be programmed later to return a specific value for the
        // "unknown" object case.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(null);

        // 1. Null input should return null (converter is irrelevant but must be non‑null)
        assertNull(StringConversions.toOffsetDateTime(null, mockConverter));

        // 2. Convert an ISO‑8601 string with an explicit offset
        String iso = "2023-01-02T03:04:05+02:00";
        OffsetDateTime expected = OffsetDateTime.parse(iso);
        OffsetDateTime fromString = StringConversions.toOffsetDateTime(iso, mockConverter);
        assertEquals("String conversion failed", expected, fromString);

        // 3. Convert a java.util.Date – the resulting OffsetDateTime must represent the same instant
        Date date = Date.from(expected.toInstant());
        OffsetDateTime fromDate = StringConversions.toOffsetDateTime(date, mockConverter);
        assertEquals("Date conversion produced a different instant",
                expected.toInstant(), fromDate.toInstant());

        // 4. When the source object is not directly convertible, the supplied Converter should be used.
        //    We mock a Converter that simply returns the expected OffsetDateTime for a dummy object.
        Object unknown = new Object();
        Mockito.when(mockConverter.convert(unknown, OffsetDateTime.class)).thenReturn(expected);

        OffsetDateTime fromConverter = StringConversions.toOffsetDateTime(unknown, mockConverter);
        assertEquals("Converter‑based conversion failed", expected, fromConverter);
        Mockito.verify(mockConverter).convert(unknown, OffsetDateTime.class);
    }
}
