package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_isGzipped_3_SBDTest {

    @Test
    public void testIsGzipped() {
        // null input – should be reported as not gzipped
        assertFalse(ByteUtilities.isGzipped(null));

        // empty array – too short to be a gzip stream
        assertFalse(ByteUtilities.isGzipped(new byte[0]));

        // single‑byte array – also too short
        assertFalse(ByteUtilities.isGzipped(new byte[]{(byte) 0x1f}));

        // correct gzip header (0x1f, 0x8b) with extra bytes
        byte[] gzipped = new byte[]{(byte) 0x1f, (byte) 0x8b, 0x00, 0x00};
        assertTrue(ByteUtilities.isGzipped(gzipped));

        // wrong first byte
        byte[] wrongFirst = new byte[]{(byte) 0x00, (byte) 0x8b};
        assertFalse(ByteUtilities.isGzipped(wrongFirst));

        // wrong second byte
        byte[] wrongSecond = new byte[]{(byte) 0x1f, (byte) 0x00};
        assertFalse(ByteUtilities.isGzipped(wrongSecond));

        // longer array that still starts with the gzip magic numbers
        byte[] longArray = new byte[50];
        longArray[0] = (byte) 0x1f;
        longArray[1] = (byte) 0x8b;
        assertTrue(ByteUtilities.isGzipped(longArray));
    }
}
