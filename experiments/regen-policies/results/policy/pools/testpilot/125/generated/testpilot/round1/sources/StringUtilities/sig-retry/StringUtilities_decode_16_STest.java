package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_decode_16_STest {

    @Test
    public void testDecode() {
        // null input should throw NullPointerException (current implementation behavior)
        try {
            StringUtilities.decode(null);
            fail("decode(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }

        // empty string should return an empty byte array
        assertArrayEquals("decode(\"\") should return empty array",
                new byte[0], StringUtilities.decode(""));

        // standard hex string (lower case)
        byte[] expected1 = new byte[] { (byte)0x00, (byte)0xFF, (byte)0x7A };
        assertArrayEquals("decode(\"00ff7a\") failed",
                expected1, StringUtilities.decode("00ff7a"));

        // mixed‑case hex string
        byte[] expected2 = new byte[] { (byte)0xAB, (byte)0xCD };
        assertArrayEquals("decode(\"aBcD\") failed",
                expected2, StringUtilities.decode("aBcD"));

        // verify that an odd‑length string throws an IllegalArgumentException
        try {
            StringUtilities.decode("ABC"); // 3 characters – not a full byte
            fail("decode should throw IllegalArgumentException for odd‑length input");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
