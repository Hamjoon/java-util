package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;

public class IOUtilities_inputStreamToBytes_14_SDUTest {

    @Test
    public void testInputStreamToBytes() {
        // ----- Test with a non‑empty stream -----
        byte[] expected = new byte[1024];
        for (int i = 0; i < expected.length; i++) {
            expected[i] = (byte) (i & 0xFF);
        }
        InputStream nonEmpty = new ByteArrayInputStream(expected);
        byte[] actual = IOUtilities.inputStreamToBytes(nonEmpty);
        assertNotNull("Result should not be null for a valid stream", actual);
        assertArrayEquals("Byte array returned must match the stream contents", expected, actual);

        // ----- Test with an empty stream -----
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        byte[] emptyResult = IOUtilities.inputStreamToBytes(empty);
        assertNotNull("Result should not be null for an empty stream", emptyResult);
        assertEquals("Empty stream should produce a zero‑length array", 0, emptyResult.length);
    }
}
