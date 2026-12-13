package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#createCipherBytes(String, int)}.
 */
public class EncryptionUtilities_createCipherBytes_15_SBDTest {

    @Test
    public void testCreateCipherBytes() {
        // Known MD5 hash of the string "password"
        // MD5("password") = 5f4dcc3b5aa765d61d8327deb882cf99
        String md5Hex = "5f4dcc3b5aa765d61d8327deb882cf99";

        // 128‑bit key: need 128/8 = 16 characters from the hex string
        byte[] expected128 = md5Hex.substring(0, 16).getBytes(StandardCharsets.UTF_8);
        byte[] actual128 = EncryptionUtilities.createCipherBytes("password", 128);
        assertArrayEquals("128‑bit key bytes should match the first 16 hex characters", expected128, actual128);

        // 256‑bit key: need 256/8 = 32 characters (full MD5 hex string)
        byte[] expected256 = md5Hex.substring(0, 32).getBytes(StandardCharsets.UTF_8);
        byte[] actual256 = EncryptionUtilities.createCipherBytes("password", 256);
        assertArrayEquals("256‑bit key bytes should match the full MD5 hex string", expected256, actual256);
    }
}
