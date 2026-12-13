package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_decode_1_SBDTest {

    @Test
    public void testDecode() {
        // Empty string should yield an empty byte array
        byte[] empty = ByteUtilities.decode("");
        assertNotNull("Result for empty string should not be null", empty);
        assertEquals("Empty string should produce array of length 0", 0, empty.length);

        // Normal hex string conversion
        byte[] normal = ByteUtilities.decode("1F8B3C");
        assertArrayEquals("Hex string \"1F8B3C\" should decode correctly",
                new byte[] { (byte)0x1F, (byte)0x8B, (byte)0x3C }, normal);

        // All F's should become -1 (0xFF) in signed byte representation
        byte[] allFs = ByteUtilities.decode("FFFF");
        assertArrayEquals("Hex string \"FFFF\" should decode to two -1 bytes",
                new byte[] { (byte)0xFF, (byte)0xFF }, allFs);

        // Odd length string should return null
        assertNull("Odd length input should return null", ByteUtilities.decode("1"));

        // Invalid hex character: Character.digit returns -1, which the implementation
        // uses directly, resulting in a byte value of -16 (0xF0) for "G0"
        byte[] invalid = ByteUtilities.decode("G0");
        assertNotNull("Result for string with invalid hex character should not be null", invalid);
        assertEquals("Invalid input should still produce an array of length 1", 1, invalid.length);
        assertEquals("Byte value for \"G0\" should be (byte)-16", (byte)-16, invalid[0]);
    }
}
