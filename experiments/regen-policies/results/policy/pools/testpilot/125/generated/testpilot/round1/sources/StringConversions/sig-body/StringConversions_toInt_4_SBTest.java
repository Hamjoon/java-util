package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toInt_4_SBTest {

    @Test
    public void testToInt() {
        // Empty string should return 0
        assertEquals(Integer.valueOf(0), StringConversions.toInt("", null));

        // Valid integer strings
        assertEquals(Integer.valueOf(123), StringConversions.toInt("123", null));
        assertEquals(Integer.valueOf(-456), StringConversions.toInt("-456", null));
        assertEquals(Integer.valueOf(7), StringConversions.toInt("007", null));

        // Out‑of‑range positive integer (greater than Integer.MAX_VALUE)
        try {
            StringConversions.toInt("2147483648", null);
            fail("Expected IllegalArgumentException for out‑of‑range positive value");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Out‑of‑range negative integer (less than Integer.MIN_VALUE)
        try {
            StringConversions.toInt("-2147483649", null);
            fail("Expected IllegalArgumentException for out‑of‑range negative value");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Non‑numeric string should also cause IllegalArgumentException
        try {
            StringConversions.toInt("abc", null);
            fail("Expected IllegalArgumentException for non‑numeric value");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
