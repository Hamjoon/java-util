package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.ZoneId;

public class ZonedDateTimeConversions_toLocalDate_5_STest {

    @Test
    public void testToLocalDate() {
        // 1. Convert a ZonedDateTime – the most direct supported type.
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 10, 30, 0, 0, ZoneId.of("UTC"));
        LocalDate expectedFromZdt = LocalDate.of(2023, 5, 15);
        LocalDate actualFromZdt = ZonedDateTimeConversions.toLocalDate(zdt, null);
        assertEquals("ZonedDateTime should be converted to its LocalDate part", expectedFromZdt, actualFromZdt);

        // 2. Convert a java.time.LocalDate – should be returned unchanged.
        LocalDate originalLocalDate = LocalDate.of(2021, 12, 31);
        LocalDate actualFromLocalDate = ZonedDateTimeConversions.toLocalDate(originalLocalDate, null);
        assertSame("LocalDate should be returned as‑is", originalLocalDate, actualFromLocalDate);

        // 3. Convert a String in ISO‑8601 format – the conversion should parse the date.
        String isoDateString = "2022-08-04";
        LocalDate expectedFromString = LocalDate.of(2022, 8, 4);
        LocalDate actualFromString = ZonedDateTimeConversions.toLocalDate(isoDateString, null);
        assertEquals("ISO‑8601 date string should be parsed to LocalDate", expectedFromString, actualFromString);

        // 4. Null input should yield null (graceful handling).
        assertNull("Null input should return null", ZonedDateTimeConversions.toLocalDate(null, null));
    }
}
