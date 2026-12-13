package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class IOUtilities_inputStreamToBytes_14_SUTest {

    @Test
    public void testInputStreamToBytes() throws Exception {
        // ----- Normal non‑empty stream -----
        byte[] expected = "Hello, world!".getBytes(StandardCharsets.UTF_8);
        InputStream normal = new ByteArrayInputStream(expected);
        byte[] actual = IOUtilities.inputStreamToBytes(normal);
        assertArrayEquals("Byte array should match the original data", expected, actual);
        // The original stream should now be exhausted
        assertEquals("Stream should be at EOF after conversion", -1, normal.read());

        // ----- Empty stream -----
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        byte[] emptyResult = IOUtilities.inputStreamToBytes(empty);
        assertArrayEquals("Empty stream should yield empty byte array", new byte[0], emptyResult);

        // ----- Null argument -----
        try {
            IOUtilities.inputStreamToBytes(null);
            fail("Calling inputStreamToBytes(null) should throw NullPointerException");
        } catch (NullPointerException ignored) {
            // Expected behaviour
        }
    }
}
