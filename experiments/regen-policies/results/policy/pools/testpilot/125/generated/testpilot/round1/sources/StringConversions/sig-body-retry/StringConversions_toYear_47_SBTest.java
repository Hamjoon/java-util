package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import java.time.Year;
import java.util.Date;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringConversions_toYear_47_SBTest {

    @Test
    public void testToYear() {
        // 1. Simple 4‑digit year string
        assertEquals(Year.of(2023), StringConversions.toYear("2023", null));

        // 2. String with surrounding whitespace – should be trimmed
        assertEquals(Year.of(2022), StringConversions.toYear(" 2022 ", null));

        // 3. Null input – method throws IllegalArgumentException (cannot parse 'null')
        try {
            StringConversions.toYear(null, null);
            fail("Expected IllegalArgumentException for null input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unable to parse 4-digit year"));
            assertThat(e.getMessage(), Matchers.containsString("null"));
        }

        // 4. Non‑String input (Date) – cast fails, fallback to toZonedDateTime succeeds
        Date epoch = new Date(0L); // 1970‑01‑01T00:00:00Z
        assertEquals(Year.of(1970), StringConversions.toYear(epoch, null));

        // 5. Unparsable string that also cannot be turned into a ZonedDateTime – should throw
        try {
            StringConversions.toYear("not-a-date", null);
            fail("Expected IllegalArgumentException for unparsable string");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unable to parse 4-digit year"));
            assertThat(e.getMessage(), Matchers.containsString("not-a-date"));
        }
    }
}
