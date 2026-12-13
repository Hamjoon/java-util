package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toLong_5_SBTest {

    @Test
    public void testToLong() {
        // 1. null input should be treated as empty and return 0L
        assertEquals(Long.valueOf(0L), StringConversions.toLong(null, null));

        // 2. Empty string should return 0L
        assertEquals(Long.valueOf(0L), StringConversions.toLong("", null));

        // 3. Valid long string should be parsed correctly
        assertEquals(Long.valueOf(1234567890123L), StringConversions.toLong("1234567890123", null));

        // 4. String that cannot be parsed as a long should cause IllegalArgumentException
        try {
            StringConversions.toLong("notANumber", null);
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException e) {
            // expected – verify the message contains the original value
            assertTrue(e.getMessage().contains("notANumber"));
        }

        // 5. A numeric string that is out of the long range should also cause IllegalArgumentException
        // Long.MAX_VALUE + 1
        String outOfRange = "9223372036854775808";
        try {
            StringConversions.toLong(outOfRange, null);
            fail("Expected IllegalArgumentException for out‑of‑range input");
        } catch (IllegalArgumentException e) {
            // expected
            assertTrue(e.getMessage().contains(outOfRange));
        }
    }
}
