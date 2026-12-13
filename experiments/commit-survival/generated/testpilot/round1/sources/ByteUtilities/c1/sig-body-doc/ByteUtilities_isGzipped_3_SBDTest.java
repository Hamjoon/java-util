package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_isGzipped_3_SBDTest {

    @Test
    public void testIsGzipped() {
        // A byte array that starts with the GZIP magic numbers 0x1f, 0x8b
        byte[] gzipped = new byte[] { (byte) 0x1f, (byte) 0x8b, 0x00, 0x00 };
        assertTrue("Array with GZIP header should be reported as gzipped", ByteUtilities.isGzipped(gzipped));

        // A byte array that does NOT start with the GZIP magic numbers
        byte[] notGzipped = new byte[] { 0x00, 0x00, (byte) 0x1f, (byte) 0x8b };
        assertFalse("Array without GZIP header should not be reported as gzipped", ByteUtilities.isGzipped(notGzipped));
    }
}
