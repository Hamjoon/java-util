package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toInt_4_SBTest {

    @Test
    public void testToInt() {
        // 1. Empty string should return 0
        assertEquals(Integer.valueOf(0), StringConversions.toInt("", null));

        // 2. Null input should be treated as empty (StringUtilities.isEmpty handles null) and return 0
        assertEquals(Integer.valueOf(0), StringConversions.toInt(null, null));

        // 3. Valid integer string should be parsed correctly
        assertEquals(Integer.valueOf(123), StringConversions.toInt("123", null));

        // 4. Integer.MAX_VALUE should be parsed correctly
        assertEquals(Integer.valueOf(Integer.MAX_VALUE), StringConversions.toInt(String.valueOf(Integer.MAX_VALUE), null));

        // 5. Value just above Integer.MAX_VALUE should cause IllegalArgumentException
        String justAboveMax = String.valueOf((long) Integer.MAX_VALUE + 1L);
        try {
            StringConversions.toInt(justAboveMax, null);
            fail("Expected IllegalArgumentException for value above Integer.MAX_VALUE");
        } catch (IllegalArgumentException e) {
            // expected
            assertTrue(e.getMessage().contains("not parseable as an int value"));
        }

        // 6. Non‑numeric string should cause IllegalArgumentException
        try {
            StringConversions.toInt("abc123", null);
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException e) {
            // expected
            assertTrue(e.getMessage().contains("not parseable as an int value"));
        }
    }
}
