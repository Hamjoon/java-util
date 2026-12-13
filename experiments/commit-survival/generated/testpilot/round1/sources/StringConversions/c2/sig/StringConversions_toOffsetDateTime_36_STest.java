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
        // 1. Null input should return null (converter is irrelevant)
        assertNull(StringConversions.toOffsetDateTime(null, null));

        // 2. Convert an ISO‑8601 string with an explicit offset
        String iso = "2023-01-02T03:04:05+02:00";
        OffsetDateTime expected = OffsetDateTime.parse(iso);
        OffsetDateTime fromString = StringConversions.toOffsetDateTime(iso, null);
        assertEquals("String conversion failed", expected, fromString);

        // 3. Convert a java.util.Date – the resulting OffsetDateTime must represent the same instant
        Date date = Date.from(expected.toInstant());
        OffsetDateTime fromDate = StringConversions.toOffsetDateTime(date, null);
        assertEquals("Date conversion produced a different instant",
                expected.toInstant(), fromDate.toInstant());

        // 4. When the source object is not directly convertible, the supplied Converter should be used.
        //    We mock a Converter that simply returns the expected OffsetDateTime for a dummy object.
        Object unknown = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(unknown, OffsetDateTime.class)).thenReturn(expected);

        OffsetDateTime fromConverter = StringConversions.toOffsetDateTime(unknown, mockConverter);
        assertEquals("Converter‑based conversion failed", expected, fromConverter);
        Mockito.verify(mockConverter).convert(unknown, OffsetDateTime.class);
    }
}
