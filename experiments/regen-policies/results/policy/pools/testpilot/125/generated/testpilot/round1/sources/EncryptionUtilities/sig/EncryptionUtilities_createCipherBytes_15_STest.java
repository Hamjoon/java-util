package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class EncryptionUtilities_createCipherBytes_15_STest {

    @Test
    public void testCreateCipherBytes() {
        // Arrange
        String key1 = "testKey";
        String key2 = "differentKey";
        int bitsNeeded = 128; // 16 bytes

        // Act
        byte[] result1 = EncryptionUtilities.createCipherBytes(key1, bitsNeeded);
        byte[] result1Again = EncryptionUtilities.createCipherBytes(key1, bitsNeeded);
        byte[] result2 = EncryptionUtilities.createCipherBytes(key2, bitsNeeded);
        byte[] resultLonger = EncryptionUtilities.createCipherBytes(key1, 256); // 32 bytes

        // Assert
        // Result should not be null
        assertNotNull("Resulting byte array should not be null", result1);

        // Length must match bitsNeeded / 8
        assertEquals("Byte array length should match bitsNeeded/8", bitsNeeded / 8, result1.length);

        // Deterministic: same inputs produce identical output
        assertArrayEquals("Same key and bitsNeeded must produce identical byte arrays", result1, result1Again);

        // Different keys should produce different byte arrays (very unlikely to be equal)
        assertFalse("Different keys should produce different byte arrays",
                Arrays.equals(result1, result2));

        // Changing bitsNeeded changes the length of the output
        assertEquals("Longer bitsNeeded should produce longer byte array",
                256 / 8, resultLonger.length);
    }
}
