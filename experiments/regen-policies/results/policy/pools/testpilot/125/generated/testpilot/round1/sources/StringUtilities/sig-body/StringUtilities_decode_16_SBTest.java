package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_decode_16_SBTest {

    @Test
    public void testDecode() {
        // Normal mixed‑case hex string
        String hex = "0A1b2C";
        byte[] expected = new byte[] { (byte)0x0A, (byte)0x1B, (byte)0x2C };
        assertArrayEquals("Decoding mixed‑case hex should produce correct bytes", expected,
                StringUtilities.decode(hex));

        // Lower‑case hex string
        String lower = "ff00aa";
        byte[] expectedLower = new byte[] { (byte)0xFF, (byte)0x00, (byte)0xAA };
        assertArrayEquals("Decoding lower‑case hex should produce correct bytes", expectedLower,
                StringUtilities.decode(lower));

        // Odd length string should return null
        String odd = "ABC";
        assertNull("Decoding an odd‑length string must return null", StringUtilities.decode(odd));
    }
}
