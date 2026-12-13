package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class DateUtilities_parseDate_1_SBDUTest {

    @Test
    public void testParseDate() {
        // Ensure deterministic results by fixing the default time‑zone to UTC
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // Various supported input formats
            String[] inputs = {
                    "12-31-2023",          // MM-DD-YYYY
                    "2023/12/31",          // YYYY/MM/DD
                    "January 6th, 2024",   // Month Day, Year (with suffix)
                    "17 Jan 2024",         // Day Month Year (short month)
                    "2024 Jan 31"          // Year Month Day (short month)
            };

            // Expected dates (midnight UTC)
            LocalDate[] expectedLocalDates = {
                    LocalDate.of(2023, 12, 31),
                    LocalDate.of(2023, 12, 31),
                    LocalDate.of(2024, 1, 6),
                    LocalDate.of(2024, 1, 17),
                    LocalDate.of(2024, 1, 31)
            };

            for (int i = 0; i < inputs.length; i++) {
                Date actual = DateUtilities.parseDate(inputs[i]);
                Date expected = Date.from(expectedLocalDates[i]
                        .atStartOfDay(ZoneId.of("UTC"))
                        .toInstant());
                assertEquals("Parsing \"" + inputs[i] + "\"", expected, actual);
            }

            // Null and empty input should yield null
            assertNull(DateUtilities.parseDate(null));
            assertNull(DateUtilities.parseDate(""));
        } finally {
            // Restore original default time‑zone
            TimeZone.setDefault(original);
        }
    }
}
