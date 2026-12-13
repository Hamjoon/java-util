package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ByteUtilities_isGzipped_4_SBDTest {

    @Test
    public void testIsGzipped() {
        // null input
        assertFalse("null should not be considered gzipped", ByteUtilities.isGzipped(null));

        // empty array
        assertFalse("empty array should not be considered gzipped", ByteUtilities.isGzipped(new byte[0]));

        // array with only one byte (cannot contain the two‑byte gzip magic)
        assertFalse("single‑byte array should not be considered gzipped", ByteUtilities.isGzipped(new byte[]{(byte) 0x1f}));

        // correct gzip magic numbers only (minimum valid header)
        assertTrue("exact gzip magic header should be recognized", ByteUtilities.isGzipped(new byte[]{(byte) 0x1f, (byte) 0x8b}));

        // correct gzip magic numbers with additional data
        assertTrue("gzip header followed by data should be recognized",
                ByteUtilities.isGzipped(new byte[]{(byte) 0x1f, (byte) 0x8b, 0x00, 0x01, 0x02}));

        // wrong second byte
        assertFalse("incorrect second byte should not be recognized as gzipped",
                ByteUtilities.isGzipped(new byte[]{(byte) 0x1f, (byte) 0x00}));

        // gzip magic numbers not at the start of the array
        assertFalse("gzip magic not at the start should not be recognized",
                ByteUtilities.isGzipped(new byte[]{0x00, (byte) 0x1f, (byte) 0x8b}));
    }
}
