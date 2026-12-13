package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringConversions_toInt_4_SBTest {

    @Test
    public void testToInt() {
        // Empty string should be interpreted as 0
        assertEquals(Integer.valueOf(0), StringConversions.toInt("", null));

        // Normal integer strings
        assertEquals(Integer.valueOf(123), StringConversions.toInt("123", null));
        assertEquals(Integer.valueOf(-45), StringConversions.toInt("-45", null));

        // Value just beyond Integer.MAX_VALUE should cause IllegalArgumentException
        try {
            StringConversions.toInt("2147483648", null); // Integer.MAX_VALUE + 1
            fail("Expected IllegalArgumentException for out‑of‑range integer string");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("not parseable"));
        }

        // Completely non‑numeric string should also cause IllegalArgumentException
        try {
            StringConversions.toInt("abc", null);
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("not parseable"));
        }
    }
}
