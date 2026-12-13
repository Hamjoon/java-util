package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toByte_2_SBTest {

    @Test
    public void testToByte() {
        // 1. Empty string should return 0 (as a byte)
        Byte resultEmpty = StringConversions.toByte("", null);
        assertEquals(Byte.valueOf((byte)0), resultEmpty);

        // 2. Valid byte string within range should be parsed correctly
        Byte resultPositive = StringConversions.toByte("42", null);
        assertEquals(Byte.valueOf((byte)42), resultPositive);

        Byte resultNegative = StringConversions.toByte("-128", null);
        assertEquals(Byte.valueOf(Byte.MIN_VALUE), resultNegative);

        // 3. Numeric string outside the byte range should cause IllegalArgumentException
        try {
            StringConversions.toByte("128", null);
            fail("Expected IllegalArgumentException for value outside byte range");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("not parseable as a byte value"));
        }

        try {
            StringConversions.toByte("-129", null);
            fail("Expected IllegalArgumentException for value outside byte range");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("not parseable as a byte value"));
        }

        // 4. Non‑numeric string should also cause IllegalArgumentException
        try {
            StringConversions.toByte("notANumber", null);
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("not parseable as a byte value"));
        }
    }
}
