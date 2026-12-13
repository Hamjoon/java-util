package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringConversions_toLong_5_SBTest {

    @Test
    public void testToLong() {
        // Empty string should be interpreted as 0L
        assertEquals(Long.valueOf(0L), StringConversions.toLong("", null));

        // Normal numeric string should be parsed correctly
        assertEquals(Long.valueOf(12345L), StringConversions.toLong("12345", null));

        // Non‑numeric string should cause IllegalArgumentException
        try {
            StringConversions.toLong("abc", null);
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("not parseable"));
        }

        // Numeric string outside the Long range should also cause IllegalArgumentException
        try {
            // Long.MAX_VALUE + 1
            StringConversions.toLong("9223372036854775808", null);
            fail("Expected IllegalArgumentException for out‑of‑range input");
        } catch (IllegalArgumentException e) {
            // Expected – no further assertions needed
        }
    }
}
