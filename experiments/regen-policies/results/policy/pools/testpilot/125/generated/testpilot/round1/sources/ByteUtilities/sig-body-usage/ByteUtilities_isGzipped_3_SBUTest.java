package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_isGzipped_3_SBUTest {

    @Test
    public void testIsGzipped() {
        // null input should be treated as not gzipped
        assertFalse("null array should return false", ByteUtilities.isGzipped(null));

        // empty array
        assertFalse("empty array should return false", ByteUtilities.isGzipped(new byte[0]));

        // array with length 1
        assertFalse("single‑byte array should return false", ByteUtilities.isGzipped(new byte[]{(byte)0x1f}));

        // array with wrong magic numbers
        assertFalse("wrong magic numbers should return false", ByteUtilities.isGzipped(new byte[]{0x00, 0x00}));
        assertFalse("only first magic byte correct should return false", ByteUtilities.isGzipped(new byte[]{(byte)0x1f, 0x00}));
        assertFalse("only second magic byte correct should return false", ByteUtilities.isGzipped(new byte[]{0x00, (byte)0x8b}));

        // correct GZIP magic numbers, minimal length
        assertTrue("exact magic header should be true", ByteUtilities.isGzipped(new byte[]{(byte)0x1f, (byte)0x8b}));

        // correct magic numbers with additional data
        byte[] longer = new byte[]{(byte)0x1f, (byte)0x8b, 0x08, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
                                   0x03, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        assertTrue("longer array starting with magic header should be true", ByteUtilities.isGzipped(longer));
    }
}
