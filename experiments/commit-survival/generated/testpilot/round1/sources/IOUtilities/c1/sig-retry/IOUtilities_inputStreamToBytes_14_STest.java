package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.InputStream;
import java.io.ByteArrayInputStream;

public class IOUtilities_inputStreamToBytes_14_STest {

    @Test
    public void testInputStreamToBytes() throws Exception {
        // 1. Verify that a non‑empty stream is fully read.
        byte[] expected = new byte[256];
        for (int i = 0; i < expected.length; i++) {
            expected[i] = (byte) i;
        }
        InputStream nonEmpty = new ByteArrayInputStream(expected);
        byte[] actual = IOUtilities.inputStreamToBytes(nonEmpty);
        assertArrayEquals("Bytes read from non‑empty stream should match source", expected, actual);

        // 2. Verify that an empty stream returns an empty byte array.
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        byte[] emptyResult = IOUtilities.inputStreamToBytes(empty);
        assertArrayEquals("Empty stream should produce empty byte array", new byte[0], emptyResult);

        // 3. Verify that passing null returns null (as per current implementation).
        byte[] nullResult = IOUtilities.inputStreamToBytes(null);
        assertNull("Calling inputStreamToBytes(null) should return null", nullResult);
    }
}
