package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import java.util.Date;

public class StringConversions_toLocalDate_29_SBTest {

    @Test
    public void testToLocalDate() {
        // No converter needed for these simple cases – pass null
        Converter converter = null;

        // 1. LocalDate input should be returned unchanged
        LocalDate ld = LocalDate.of(2021, 5, 20);
        assertEquals(ld, StringConversions.toLocalDate(ld, converter));

        // 2. LocalDateTime input – only the date part should be kept
        LocalDateTime ldt = LocalDateTime.of(2021, 5, 20, 15, 30, 45);
        assertEquals(ld, StringConversions.toLocalDate(ldt, converter));

        // 3. ZonedDateTime input – date part should be extracted
        ZonedDateTime zdtUtc = ZonedDateTime.of(2021, 5, 20, 15, 30, 45, 0, ZoneId.of("UTC"));
        assertEquals(ld, StringConversions.toLocalDate(zdtUtc, converter));

        // 4. java.util.Date input – should be interpreted in the system default zone
        Instant instant = ld.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Date date = Date.from(instant);
        assertEquals(ld, StringConversions.toLocalDate(date, converter));

        // 5. String input in ISO‑8601 format – should be parsed to a LocalDate
        String isoDate = "2021-05-20";
        assertEquals(ld, StringConversions.toLocalDate(isoDate, converter));

        // 6. Null input – should return null
        assertNull(StringConversions.toLocalDate(null, converter));
    }
}
