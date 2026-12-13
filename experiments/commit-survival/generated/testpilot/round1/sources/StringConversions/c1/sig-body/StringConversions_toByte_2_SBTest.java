package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toByte_2_SBTest {

    @Test
    public void testToByte() {
        // 1. Empty string should return 0 (byte)
        Byte emptyResult = StringConversions.toByte("", null);
        assertEquals(Byte.valueOf((byte)0), emptyResult);

        // 2. Valid byte string should be parsed correctly
        Byte validResult = StringConversions.toByte("42", null);
        assertEquals(Byte.valueOf((byte)42), validResult);

        // 3. Out‑of‑range or non‑numeric string should cause IllegalArgumentException
        try {
            StringConversions.toByte("999", null);
            fail("Expected IllegalArgumentException for out‑of‑range value");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("999"));
        }

        try {
            StringConversions.toByte("notANumber", null);
            fail("Expected IllegalArgumentException for non‑numeric value");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("notANumber"));
        }
    }
}
