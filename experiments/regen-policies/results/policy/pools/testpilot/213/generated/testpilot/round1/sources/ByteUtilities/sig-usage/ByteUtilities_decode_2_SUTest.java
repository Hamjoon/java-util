package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_decode_2_SUTest {

    @Test
    public void testDecode() {
        // ----- valid hex strings (uppercase) -----
        byte[] expected = new byte[] {(byte)0x1F, (byte)0x8B, (byte)0x3C};
        byte[] actual = ByteUtilities.decode("1F8B3C");
        assertArrayEquals("Decoding uppercase hex failed", expected, actual);

        // ----- valid hex strings (lowercase) -----
        byte[] actualLower = ByteUtilities.decode("1f8b3c");
        assertArrayEquals("Decoding lowercase hex failed", expected, actualLower);

        // ----- odd‑length string should be considered invalid -----
        assertNull("Odd‑length hex string should return null", ByteUtilities.decode("1F8"));

        // ----- non‑hex characters should be considered invalid -----
        assertNull("Hex string with non‑hex characters should return null", ByteUtilities.decode("ZZ"));
    }
}
