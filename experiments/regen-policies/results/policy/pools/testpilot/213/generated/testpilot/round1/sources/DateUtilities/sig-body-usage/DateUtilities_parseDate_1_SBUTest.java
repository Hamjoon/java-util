package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.*;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

public class DateUtilities_parseDate_1_SBUTest {

    @Test
    public void testParseDate() {
        // Build expected Date values for a variety of supported formats
        ZoneId systemZone = ZoneId.systemDefault();

        Map<String, Date> expectations = new LinkedHashMap<>();

        // MM/DD/YYYY (flexible separators)
        expectations.put("12-31-2023", Date.from(LocalDate.of(2023, 12, 31)
                .atStartOfDay(systemZone).toInstant()));
        expectations.put("12/31/2023", Date.from(LocalDate.of(2023, 12, 31)
                .atStartOfDay(systemZone).toInstant()));
        expectations.put("12.31.2023", Date.from(LocalDate.of(2023, 12, 31)
                .atStartOfDay(systemZone).toInstant()));

        // YYYY/MM/DD (flexible separators)
        expectations.put("2023-12-31", Date.from(LocalDate.of(2023, 12, 31)
                .atStartOfDay(systemZone).toInstant()));
        expectations.put("2023/12/31", Date.from(LocalDate.of(2023, 12, 31)
                .atStartOfDay(systemZone).toInstant()));
        expectations.put("2023.12.31", Date.from(LocalDate.of(2023, 12, 31)
                .atStartOfDay(systemZone).toInstant()));

        // Month Day, Year
        expectations.put("January 6th, 2024", Date.from(LocalDate.of(2024, 1, 6)
                .atStartOfDay(systemZone).toInstant()));
        expectations.put("Jan 6, 2024", Date.from(LocalDate.of(2024, 1, 6)
                .atStartOfDay(systemZone).toInstant()));

        // Day Month Year
        expectations.put("17th January 2024", Date.from(LocalDate.of(2024, 1, 17)
                .atStartOfDay(systemZone).toInstant()));
        expectations.put("17 Jan 2024", Date.from(LocalDate.of(2024, 1, 17)
                .atStartOfDay(systemZone).toInstant()));

        // Year Month Day
        expectations.put("2024 January 31st", Date.from(LocalDate.of(2024, 1, 31)
                .atStartOfDay(systemZone).toInstant()));
        expectations.put("2024 Jan 31", Date.from(LocalDate.of(2024, 1, 31)
                .atStartOfDay(systemZone).toInstant()));

        // Full Unix format with explicit zone (EST = UTC‑05:00)
        ZoneId est = ZoneId.of("EST", ZoneId.SHORT_IDS);
        expectations.put("Sat Jan 6 11:06:10 EST 2024",
                Date.from(ZonedDateTime.of(2024, 1, 6, 11, 6, 10, 0, est).toInstant()));

        // Execute the method under test for each input and verify the result
        for (Map.Entry<String, Date> entry : expectations.entrySet()) {
            String input = entry.getKey();
            Date expected = entry.getValue();

            Date actual = DateUtilities.parseDate(input);
            assertNotNull("parseDate returned null for input: " + input, actual);
            assertEquals("Mismatch for input: " + input,
                    expected.getTime(), actual.getTime());
        }
    }
}
