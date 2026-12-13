package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_decode_2_SDUTest {

    @Test
    public void testDecode() {
        // ----- valid uppercase hex string -----
        byte[] expected = new byte[] { (byte)0x1F, (byte)0x8B, (byte)0x3C };
        byte[] actual = ByteUtilities.decode("1F8B3C");
        assertArrayEquals("Decoding uppercase hex should produce the correct byte array", expected, actual);

        // ----- valid lowercase hex string (case‑insensitive) -----
        byte[] actualLower = ByteUtilities.decode("1f8b3c");
        assertArrayEquals("Decoding lowercase hex should be case‑insensitive", expected, actualLower);

        // ----- odd length string (invalid) -----
        assertNull("Decoding an odd‑length string must return null", ByteUtilities.decode("1F8"));

        // ----- non‑hex characters (invalid) -----
        assertNull("Decoding a string with non‑hex characters must return null", ByteUtilities.decode("ZZ"));
        assertNull("Decoding a mixed valid/invalid string must return null", ByteUtilities.decode("1G"));
    }
}
