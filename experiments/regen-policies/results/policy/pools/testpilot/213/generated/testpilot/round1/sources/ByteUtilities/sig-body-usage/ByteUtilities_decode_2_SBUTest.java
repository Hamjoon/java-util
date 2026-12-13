package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ByteUtilities_decode_2_SBUTest {

    @Test
    public void testDecode() {
        // ----- Valid hex string (uppercase) -----
        byte[] expectedUpper = new byte[] { (byte)0x1F, (byte)0x8B, (byte)0x3C };
        byte[] actualUpper = ByteUtilities.decode("1F8B3C");
        assertArrayEquals("Decoding uppercase hex should match expected bytes", expectedUpper, actualUpper);

        // ----- Valid hex string (lowercase) -----
        byte[] expectedLower = new byte[] { (byte)0x1F, (byte)0x8B };
        byte[] actualLower = ByteUtilities.decode("1f8b");
        assertArrayEquals("Decoding lowercase hex should be case‑insensitive", expectedLower, actualLower);

        // ----- Invalid hex string (odd length) -----
        assertNull("Odd‑length hex strings must return null", ByteUtilities.decode("1F8"));

        // ----- Invalid hex string (non‑hex characters) -----
        assertNull("Non‑hex characters must cause decode to return null", ByteUtilities.decode("ZZ"));
        assertNull("Mixed valid/invalid characters must cause decode to return null", ByteUtilities.decode("1G"));
    }
}
