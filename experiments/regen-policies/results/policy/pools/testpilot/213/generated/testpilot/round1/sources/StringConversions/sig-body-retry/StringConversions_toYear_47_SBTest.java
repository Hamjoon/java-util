package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Year;
import java.time.ZonedDateTime;
import java.time.ZoneId;

public class StringConversions_toYear_47_SBTest {

    @Test
    public void testToYear() {
        // Mock Converter – not used by the current logic but required by the signature
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Simple 4‑digit year string
        Year fromString = StringConversions.toYear("2021", mockConverter);
        assertEquals(Year.of(2021), fromString);

        // 2. Year string with surrounding whitespace (trimmed)
        Year fromStringWithSpaces = StringConversions.toYear(" 2020 ", mockConverter);
        assertEquals(Year.of(2020), fromStringWithSpaces);

        // 3. Null input should result in an IllegalArgumentException (as per current implementation)
        assertThrows(IllegalArgumentException.class,
                () -> StringConversions.toYear(null, mockConverter));

        // 4. ZonedDateTime input – the cast to String fails, fallback to toZonedDateTime returns the same object,
        //    and the year is extracted correctly.
        ZonedDateTime zdt = ZonedDateTime.of(1999, 5, 15, 12, 0, 0, 0, ZoneId.of("UTC"));
        Year fromZonedDateTime = StringConversions.toYear(zdt, mockConverter);
        assertEquals(Year.of(1999), fromZonedDateTime);
    }
}
