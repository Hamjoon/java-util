package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_isGzipped_3_SDUTest {

    @Test
    public void testIsGzipped() {
        // Positive case: proper GZIP magic numbers (0x1f, 0x8b)
        byte[] gzipped = new byte[] { (byte)0x1f, (byte)0x8b, 0x00, 0x00 };
        assertTrue("Array starting with GZIP magic bytes should be detected as gzipped", 
                   ByteUtilities.isGzipped(gzipped));

        // Negative case 1: wrong magic numbers
        byte[] notGzipped = new byte[] { (byte)0x1e, (byte)0x8b, 0x00, 0x00 };
        assertFalse("Array with incorrect first byte should not be detected as gzipped", 
                    ByteUtilities.isGzipped(notGzipped));

        // Negative case 2: correct first byte but wrong second byte
        byte[] almostGzipped = new byte[] { (byte)0x1f, (byte)0x8a };
        assertFalse("Array with wrong second magic byte should not be detected as gzipped", 
                    ByteUtilities.isGzipped(almostGzipped));

        // Negative case 3: array shorter than required header length
        byte[] tooShort = new byte[] { (byte)0x1f };
        assertFalse("Array shorter than two bytes cannot be gzipped", 
                    ByteUtilities.isGzipped(tooShort));

        // Negative case 4: null input (if method handles null gracefully)
        try {
            boolean result = ByteUtilities.isGzipped(null);
            // If no exception, the method should return false for null
            assertFalse("Null input should be treated as not gzipped", result);
        } catch (NullPointerException e) {
            // Acceptable if the implementation throws NPE; test passes
        }
    }
}
