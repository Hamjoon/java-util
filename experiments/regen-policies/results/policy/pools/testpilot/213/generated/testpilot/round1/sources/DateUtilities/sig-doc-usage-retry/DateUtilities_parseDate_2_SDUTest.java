package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.junit.Assert.assertThrows;
import java.time.*;

public class DateUtilities_parseDate_2_SDUTest {

    @Test
    public void testParseDate() {
        ZoneId utc = ZoneId.of("UTC");

        // 1. Simple month‑day‑year format, should default to start‑of‑day in the supplied zone.
        ZonedDateTime result1 = DateUtilities.parseDate("12-31-2023", utc, true);
        ZonedDateTime expected1 = ZonedDateTime.of(LocalDate.of(2023, 12, 31).atStartOfDay(), utc);
        assertEquals("Parsing MM-DD-YYYY failed", expected1, result1);

        // 2. Full Unix style with explicit EST zone – the returned ZonedDateTime must retain that zone.
        ZoneId est = ZoneId.of("EST", ZoneId.SHORT_IDS); // use short ID mapping to -05:00
        ZonedDateTime result2 = DateUtilities.parseDate("Sat Jan 6 11:06:10 EST 2024", utc, true);
        ZonedDateTime expected2 = ZonedDateTime.of(2024, 1, 6, 11, 6, 10, 0, est);
        assertEquals("Parsing Unix format with EST failed", expected2, result2);

        // 3. When ensureDateTimeAlone is true, extra non‑date text must cause an exception.
        assertThrows("Expected IllegalArgumentException for extra content with ensureDateTimeAlone=true",
                IllegalArgumentException.class,
                () -> DateUtilities.parseDate("2023-12-31 extra", utc, true));

        // 4. When ensureDateTimeAlone is false, the same string should be parsed successfully,
        //    ignoring the trailing non‑date text.
        ZonedDateTime result4 = DateUtilities.parseDate("2023-12-31 extra", utc, false);
        ZonedDateTime expected4 = ZonedDateTime.of(LocalDate.of(2023, 12, 31).atStartOfDay(), utc);
        assertEquals("Parsing with ensureDateTimeAlone=false failed", expected4, result4);
    }
}
