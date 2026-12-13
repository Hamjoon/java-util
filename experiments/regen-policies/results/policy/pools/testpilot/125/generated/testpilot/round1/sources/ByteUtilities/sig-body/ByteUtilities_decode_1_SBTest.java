package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_decode_1_SBTest {

    @Test
    public void testDecode() {
        // Normal even‑length hex string
        byte[] expected = new byte[]{0x0A, 0x1B};
        byte[] actual = ByteUtilities.decode("0A1B");
        assertArrayEquals("decode should convert hex pairs to bytes", expected, actual);

        // Case‑insensitivity – lower‑case input must yield the same result
        byte[] lowerCase = ByteUtilities.decode("0a1b");
        assertArrayEquals("decode should be case‑insensitive", expected, lowerCase);

        // Single byte (two hex characters)
        byte[] single = new byte[]{(byte) 0xFF};
        assertArrayEquals("decode should handle a single byte", single, ByteUtilities.decode("ff"));

        // Odd length string should return null
        assertNull("decode should return null for odd‑length input", ByteUtilities.decode("abc"));
    }
}
