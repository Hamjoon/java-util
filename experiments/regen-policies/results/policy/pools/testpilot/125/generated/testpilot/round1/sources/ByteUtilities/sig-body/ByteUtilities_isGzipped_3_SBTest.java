package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_isGzipped_3_SBTest {

    @Test
    public void testIsGzipped() {
        // Case 1: Valid GZIP header (0x1f, 0x8b) with additional data
        byte[] gzipped = new byte[] { (byte)0x1f, (byte)0x8b, 0x00, 0x01, 0x02 };
        assertTrue("Byte array with GZIP header should be recognized as gzipped", ByteUtilities.isGzipped(gzipped));

        // Case 2: Too short array (less than 2 bytes) – must be false
        byte[] tooShort = new byte[] { (byte)0x1f };
        assertFalse("Byte array shorter than 2 bytes cannot be gzipped", ByteUtilities.isGzipped(tooShort));

        // Case 3: Wrong header – first two bytes differ from GZIP signature
        byte[] notGzipped = new byte[] { (byte)0x00, (byte)0x00, (byte)0x1f, (byte)0x8b };
        assertFalse("Byte array with incorrect header should not be recognized as gzipped", ByteUtilities.isGzipped(notGzipped));
    }
}
