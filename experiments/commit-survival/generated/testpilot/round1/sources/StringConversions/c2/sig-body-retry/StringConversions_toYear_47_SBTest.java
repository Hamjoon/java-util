package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.time.Year;
import java.time.Instant;
import java.util.Date;

public class StringConversions_toYear_47_SBTest {

    @Test
    public void testToYear() {
        // 1. Simple numeric string
        Year y2023 = StringConversions.toYear("2023", null);
        assertEquals(Year.of(2023), y2023);

        // 2. String with surrounding whitespace (trimmed)
        Year y2022 = StringConversions.toYear("  2022  ", null);
        assertEquals(Year.of(2022), y2022);

        // 3. Null input should throw IllegalArgumentException (as per current implementation)
        try {
            StringConversions.toYear(null, null);
            fail("Expected IllegalArgumentException for null input");
        } catch (IllegalArgumentException ex) {
            // Message must contain the original input representation ("null")
            assertThat(ex.getMessage(), Matchers.containsString("null"));
            // The cause may be null or another exception; we just ensure the exception is thrown
        }

        // 4. Fallback to ZonedDateTime conversion using a java.util.Date
        // Create a Date representing 1999-07-15T12:34:56Z
        Instant instant1999 = Instant.parse("1999-07-15T12:34:56Z");
        Date date1999 = Date.from(instant1999);
        Year y1999 = StringConversions.toYear(date1999, null);
        assertEquals(Year.of(1999), y1999);

        // 5. Invalid string should throw IllegalArgumentException with proper message
        try {
            StringConversions.toYear("abcd", null);
            fail("Expected IllegalArgumentException for non‑numeric year string");
        } catch (IllegalArgumentException ex) {
            // Message must contain the original input
            assertThat(ex.getMessage(), Matchers.containsString("abcd"));
            // The cause should be the original parsing exception (if any)
            assertNotNull(ex.getCause());
        }
    }
}
