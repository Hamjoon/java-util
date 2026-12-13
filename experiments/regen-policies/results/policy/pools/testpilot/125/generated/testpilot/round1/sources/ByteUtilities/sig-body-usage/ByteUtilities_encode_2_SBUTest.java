package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ByteUtilities_encode_2_SBUTest {

    @Test
    public void testEncode() {
        // Typical case – mixed positive and negative byte values
        byte[] data = new byte[] { 0x1F, (byte)0x8B, 0x3C };
        String hex = ByteUtilities.encode(data);
        assertEquals("1F8B3C", hex);

        // Edge case – empty array should produce an empty string
        byte[] empty = new byte[0];
        assertEquals("", ByteUtilities.encode(empty));

        // Edge case – single byte with all bits set (0xFF) should produce "FF"
        byte[] allOnes = new byte[] { (byte)0xFF };
        assertEquals("FF", ByteUtilities.encode(allOnes));

        // Verify that the result is always uppercase and has the correct length
        byte[] random = new byte[] { (byte)0x0A, (byte)0xB5, (byte)0x7C, (byte)0x00 };
        String randomHex = ByteUtilities.encode(random);
        assertThat(randomHex, Matchers.matchesPattern("^[0-9A-F]+$"));
        assertEquals(random.length * 2, randomHex.length());

        // Consistency check – encode then decode should return the original array
        byte[] original = new byte[] { (byte)0xDE, (byte)0xAD, (byte)0xBE, (byte)0xEF };
        String encoded = ByteUtilities.encode(original);
        byte[] decoded = ByteUtilities.decode(encoded);
        assertArrayEquals(original, decoded);
    }
}
