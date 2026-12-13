package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toInt_4_SBTest {

    @Test
    public void testToInt() {
        // empty string should return 0
        assertEquals(Integer.valueOf(0), StringConversions.toInt("", null));

        // null input should also be treated as empty and return 0
        assertEquals(Integer.valueOf(0), StringConversions.toInt(null, null));

        // a normal integer string should be parsed correctly
        assertEquals(Integer.valueOf(42), StringConversions.toInt("42", null));

        // a negative integer string should be parsed correctly
        assertEquals(Integer.valueOf(-7), StringConversions.toInt("-7", null));

        // a value that is numerically within the int range but not directly parseable as an int
        // (e.g., a long literal that fits into int) should be converted via the fallback path
        assertEquals(Integer.valueOf(123456789), StringConversions.toInt("123456789", null));

        // a value that exceeds Integer.MAX_VALUE should cause an IllegalArgumentException
        try {
            StringConversions.toInt("2147483648", null); // Integer.MAX_VALUE + 1
            fail("Expected IllegalArgumentException for value outside int range");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // a value that is less than Integer.MIN_VALUE should also cause an IllegalArgumentException
        try {
            StringConversions.toInt("-2147483649", null); // Integer.MIN_VALUE - 1
            fail("Expected IllegalArgumentException for value outside int range");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
