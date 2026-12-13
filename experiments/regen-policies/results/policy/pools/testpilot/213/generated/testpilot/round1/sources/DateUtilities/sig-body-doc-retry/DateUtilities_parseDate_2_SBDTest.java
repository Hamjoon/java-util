package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

public class DateUtilities_parseDate_2_SBDTest {

    @Test
    public void testParseDate() {
        ZoneId defaultZone = ZoneId.of("America/New_York");

        // 1. Null or empty input should return null
        assertNull(DateUtilities.parseDate(null, defaultZone, true));
        assertNull(DateUtilities.parseDate("   ", defaultZone, true));

        // 2. Valid ISO‑8601 UTC string with strict mode
        String isoUtc = "2023-08-15T13:45:30Z";
        ZonedDateTime expectedUtc = ZonedDateTime.of(2023, 8, 15, 13, 45, 30, 0, ZoneOffset.UTC);
        ZonedDateTime actualUtc = DateUtilities.parseDate(isoUtc, defaultZone, true);
        assertEquals("Parsed UTC date should match expected", expectedUtc, actualUtc);

        // 3. Same string with extra non‑date content in strict mode should throw
        String isoWithGarbage = "2023-08-15T13:45:30Z extra text";
        try {
            DateUtilities.parseDate(isoWithGarbage, defaultZone, true);
            fail("Expected IllegalArgumentException when extra garbage is present in strict mode");
        } catch (IllegalArgumentException ignored) {
            // Expected exception
        }

        // 4. Same string with extra content in non‑strict mode should parse the date part.
        //    In non‑strict mode the parser keeps the original local time and applies the
        //    supplied default zone, resulting in a ZonedDateTime of 2023‑08‑15T13:45:30‑04:00[America/New_York].
        ZonedDateTime expectedNonStrict = ZonedDateTime.of(2023, 8, 15, 13, 45, 30, 0, defaultZone);
        ZonedDateTime actualNonStrict = DateUtilities.parseDate(isoWithGarbage, defaultZone, false);
        assertEquals("Non‑strict parsing should ignore trailing garbage and use the default zone",
                     expectedNonStrict, actualNonStrict);
    }
}
