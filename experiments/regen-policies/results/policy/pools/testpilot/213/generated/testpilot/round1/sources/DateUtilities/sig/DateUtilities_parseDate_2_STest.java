package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.LocalDateTime;
import java.time.LocalDate;

public class DateUtilities_parseDate_2_STest {

    @Test
    public void testParseDate() {
        // 1. ISO‑8601 instant with explicit UTC zone – default zone should be ignored
        ZonedDateTime utcResult = DateUtilities.parseDate(
                "2023-08-15T12:30:45Z",
                ZoneId.of("America/New_York"),
                false);
        ZonedDateTime utcExpected = ZonedDateTime.of(
                LocalDateTime.of(2023, 8, 15, 12, 30, 45),
                ZoneOffset.UTC);
        assertEquals("Parsed UTC instant should retain its zone", utcExpected, utcResult);

        // 2. Date‑only string – should be interpreted at start of day in the supplied default zone
        ZonedDateTime laResult = DateUtilities.parseDate(
                "2023-08-15",
                ZoneId.of("America/Los_Angeles"),
                false);
        ZonedDateTime laExpected = ZonedDateTime.of(
                LocalDate.of(2023, 8, 15).atStartOfDay(),
                ZoneId.of("America/Los_Angeles"));
        assertEquals("Date‑only string should be at start of day in default zone", laExpected, laResult);

        // 3. When ensureDateTimeAlone is true, a string that contains a time component must be rejected
        try {
            DateUtilities.parseDate(
                    "2023-08-15T12:00:00",
                    ZoneId.of("UTC"),
                    true);
            fail("Expected IllegalArgumentException when ensureDateTimeAlone is true and time component is present");
        } catch (IllegalArgumentException ignored) {
            // Expected path – the method should refuse a date‑time when only a date is allowed
        }
    }
}
