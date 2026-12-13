package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_isGzipped_3_SBTest {

    @Test
    public void testIsGzipped() {
        // Positive case – exact gzip header
        byte[] gzippedHeader = new byte[] {(byte)0x1f, (byte)0x8b, 0x00, 0x00};
        assertTrue("Header should be recognized as gzipped", ByteUtilities.isGzipped(gzippedHeader));

        // Positive case – header at start of a longer array
        byte[] gzippedLong = new byte[10];
        gzippedLong[0] = (byte)0x1f;
        gzippedLong[1] = (byte)0x8b;
        assertTrue("Long array starting with gzip header should be recognized", ByteUtilities.isGzipped(gzippedLong));

        // Negative case – completely different bytes
        byte[] notGzipped = new byte[] {0x00, 0x00};
        assertFalse("Array without gzip header should not be recognized", ByteUtilities.isGzipped(notGzipped));

        // Negative case – correct second byte but wrong first byte
        byte[] wrongFirst = new byte[] {(byte)0x00, (byte)0x8b};
        assertFalse("Array with wrong first byte should not be recognized", ByteUtilities.isGzipped(wrongFirst));

        // Negative case – correct first byte but wrong second byte
        byte[] wrongSecond = new byte[] {(byte)0x1f, (byte)0x00};
        assertFalse("Array with wrong second byte should not be recognized", ByteUtilities.isGzipped(wrongSecond));
    }
}
