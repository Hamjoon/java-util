package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toShort_3_SBTest {

    @Test
    public void testToShort() {
        // 1. Empty string should return 0 (as a Short)
        Short emptyResult = StringConversions.toShort("", null);
        assertEquals(Short.valueOf((short)0), emptyResult);

        // 2. Valid short value string should be parsed correctly
        Short validResult = StringConversions.toShort("123", null);
        assertEquals(Short.valueOf((short)123), validResult);

        // 3. Numeric string that exceeds Short.MAX_VALUE should cause IllegalArgumentException
        try {
            StringConversions.toShort("40000", null);
            fail("Expected IllegalArgumentException for value outside short range");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("not parseable as a short value"));
        }

        // 4. Non‑numeric string should cause IllegalArgumentException
        try {
            StringConversions.toShort("abc", null);
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("not parseable as a short value"));
        }

        // 5. String with whitespace (not a valid short) should also throw IllegalArgumentException
        try {
            StringConversions.toShort("  42  ", null);
            fail("Expected IllegalArgumentException for whitespace‑padded input");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("not parseable as a short value"));
        }
    }
}
