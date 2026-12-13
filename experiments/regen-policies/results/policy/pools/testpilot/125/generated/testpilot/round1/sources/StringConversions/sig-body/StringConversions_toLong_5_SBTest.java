package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toLong_5_SBTest {

    @Test
    public void testToLong() {
        // Empty string should be interpreted as 0L
        assertEquals(Long.valueOf(0L), StringConversions.toLong("", null));

        // Normal numeric string should be parsed correctly
        assertEquals(Long.valueOf(12345L), StringConversions.toLong("12345", null));

        // A numeric string that exceeds Long.MAX_VALUE should cause an IllegalArgumentException
        try {
            StringConversions.toLong("9223372036854775808", null); // Long.MAX_VALUE + 1
            fail("Expected IllegalArgumentException for value outside Long range");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // A non‑numeric string should also cause an IllegalArgumentException
        try {
            StringConversions.toLong("abc", null);
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
