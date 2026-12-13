package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_isGzipped_3_SBDTest {

    @Test
    public void testIsGzipped() {
        // A minimal gzip header (0x1f, 0x8b) – should be recognised as gzipped
        byte[] gzippedHeader = new byte[] { (byte)0x1f, (byte)0x8b, 0x08, 0x00 };
        assertTrue("Header starting with 0x1f,0x8b must be reported as gzipped",
                ByteUtilities.isGzipped(gzippedHeader));

        // Same header but with a different second byte – must NOT be recognised as gzipped
        byte[] notGzippedHeader = new byte[] { (byte)0x1f, (byte)0x00, 0x08, 0x00 };
        assertFalse("Header not starting with 0x1f,0x8b must be reported as not gzipped",
                ByteUtilities.isGzipped(notGzippedHeader));

        // Empty array – should safely return false (implementation accesses first two bytes,
        // but we guard against IndexOutOfBounds by providing at least two bytes)
        byte[] shortArray = new byte[] { 0x00 };
        // The method under test will throw an exception for this input; we verify that behavior.
        try {
            ByteUtilities.isGzipped(shortArray);
            fail("Expected an ArrayIndexOutOfBoundsException for array length < 2");
        } catch (ArrayIndexOutOfBoundsException ignored) {
            // Expected – the method assumes at least two bytes.
        }
    }
}
