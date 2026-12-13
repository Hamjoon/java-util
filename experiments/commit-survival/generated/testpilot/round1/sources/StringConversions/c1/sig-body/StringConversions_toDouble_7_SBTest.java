package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toDouble_7_SBTest {

    @Test
    public void testToDouble() {
        // null input should be treated as empty and return 0.0
        assertEquals(Double.valueOf(0.0), StringConversions.toDouble(null, null));

        // empty string returns 0.0
        assertEquals(Double.valueOf(0.0), StringConversions.toDouble("", null));

        // valid numeric strings
        assertEquals(Double.valueOf(123.456), StringConversions.toDouble("123.456", null));
        assertEquals(Double.valueOf(-78.9), StringConversions.toDouble("-78.9", null));
        assertEquals(Double.valueOf(1.23e4), StringConversions.toDouble("1.23e4", null));

        // invalid format should throw IllegalArgumentException
        try {
            StringConversions.toDouble("not-a-number", null);
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("not-a-number"));
        }
    }
}
