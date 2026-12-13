package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;

import java.time.*;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class DateUtilities_parseDate_1_SBUTest {

    @Test
    public void testParseDate() {
        // Force a deterministic default time‑zone for the test
        TimeZone originalTZ = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // Input strings mapped to the expected LocalDate (midnight UTC)
            Map<String, LocalDate> cases = new LinkedHashMap<>();
            cases.put("12-31-2023", LocalDate.of(2023, 12, 31));
            cases.put("2023/12/31", LocalDate.of(2023, 12, 31));
            cases.put("January 6th, 2024", LocalDate.of(2024, 1, 6));
            cases.put("Jan 6, 2024", LocalDate.of(2024, 1, 6));
            cases.put("17th January 2024", LocalDate.of(2024, 1, 17));
            cases.put("17 Jan 2024", LocalDate.of(2024, 1, 17));
            cases.put("2024 January 31st", LocalDate.of(2024, 1, 31));
            cases.put("2024 Jan 31", LocalDate.of(2024, 1, 31));
            // Full Unix format includes a time component and a specific zone (EST = UTC‑5)
            cases.put("Sat Jan 6 11:06:10 EST 2024", null);

            for (Map.Entry<String, LocalDate> entry : cases.entrySet()) {
                String input = entry.getKey();
                LocalDate expectedDate = entry.getValue();

                Date result = DateUtilities.parseDate(input);
                assertNotNull("Result should not be null for input: " + input, result);

                if (expectedDate != null) {
                    // Expected midnight at UTC for date‑only strings
                    Instant expectedInstant = expectedDate.atStartOfDay(ZoneOffset.UTC).toInstant();
                    assertEquals("Parsed date mismatch for input: " + input,
                                 Date.from(expectedInstant), result);
                } else {
                    // Expected instant for the Unix‑style string
                    ZonedDateTime expectedZdt = ZonedDateTime.of(
                            2024, 1, 6, 11, 6, 10, 0,
                            ZoneId.of("America/New_York")); // EST (UTC‑5)
                    Instant expectedInstant = expectedZdt.toInstant();
                    assertEquals("Unix format parsing mismatch for input: " + input,
                                 Date.from(expectedInstant), result);
                }
            }

            // Verify handling of empty and null inputs
            assertNull("Empty string should return null", DateUtilities.parseDate(""));
            assertNull("Null input should return null", DateUtilities.parseDate(null));

        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(originalTZ);
        }
    }
}
