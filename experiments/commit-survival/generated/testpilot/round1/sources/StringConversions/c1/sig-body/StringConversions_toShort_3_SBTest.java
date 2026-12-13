package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toShort_3_SBTest {

    @Test
    public void testToShort() {
        // null and empty strings should return 0
        assertEquals(Short.valueOf((short)0), StringConversions.toShort(null, null));
        assertEquals(Short.valueOf((short)0), StringConversions.toShort("", null));
        assertEquals(Short.valueOf((short)0), StringConversions.toShort("   ", null)); // whitespace considered empty by StringUtilities

        // valid short values parsed directly
        assertEquals(Short.valueOf((short)123), StringConversions.toShort("123", null));
        assertEquals(Short.valueOf(Short.MAX_VALUE), StringConversions.toShort(String.valueOf(Short.MAX_VALUE), null));
        assertEquals(Short.valueOf(Short.MIN_VALUE), StringConversions.toShort(String.valueOf(Short.MIN_VALUE), null));

        // value just outside the short range should cause IllegalArgumentException
        try {
            StringConversions.toShort(String.valueOf((int)Short.MAX_VALUE + 1), null);
            fail("Expected IllegalArgumentException for value outside short range");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // non‑numeric string should also cause IllegalArgumentException
        try {
            StringConversions.toShort("abc", null);
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
