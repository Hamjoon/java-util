package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import java.util.Date;

public class StringConversions_toLocalDate_29_SBTest {

    @Test
    public void testToLocalDate() {
        // Use a real Converter instance – it knows how to handle the various
        // temporal types (LocalDate, LocalDateTime, ZonedDateTime, Date, …)
        Converter converter = new Converter();

        // Expected LocalDate value for all test cases
        LocalDate ld = LocalDate.of(2021, 5, 20);

        // 1. LocalDate input – should be returned unchanged
        assertEquals(ld, converter.convert(ld, LocalDate.class));

        // 2. LocalDateTime input – only the date part should be kept
        LocalDateTime ldt = LocalDateTime.of(2021, 5, 20, 15, 30, 45);
        assertEquals(ld, converter.convert(ldt, LocalDate.class));

        // 3. ZonedDateTime input – date part should be extracted
        ZonedDateTime zdtUtc = ZonedDateTime.of(2021, 5, 20, 15, 30, 45, 0, ZoneId.of("UTC"));
        assertEquals(ld, converter.convert(zdtUtc, LocalDate.class));

        // 4. java.util.Date input – should be interpreted in the system default zone
        Instant instant = ld.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Date date = Date.from(instant);
        assertEquals(ld, converter.convert(date, LocalDate.class));

        // 5. String input in ISO‑8601 format – use the StringConversions helper directly
        String isoDate = "2021-05-20";
        assertEquals(ld, StringConversions.toLocalDate(isoDate, converter));

        // 6. Null input – should return null
        assertNull(StringConversions.toLocalDate(null, converter));
    }
}
