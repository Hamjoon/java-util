package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;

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

        // 3. When ensureDateTimeAlone is true, a date‑only string must be rejected
        try {
            DateUtilities.parseDate(
                    "2023-08-15",
                    ZoneId.of("UTC"),
                    true);
            fail("Expected IllegalArgumentException when ensureDateTimeAlone is true and date‑only string is supplied");
        } catch (IllegalArgumentException ignored) {
            // Expected – the method should refuse a date‑only string when a date‑time is required
        }
    }
}
