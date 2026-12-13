package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class IOUtilities_inputStreamToBytes_14_SBTest {

    @Test
    public void testInputStreamToBytes() {
        // Normal case: non‑empty stream should be fully read into a byte array
        byte[] expected = "Hello World".getBytes(StandardCharsets.UTF_8);
        InputStream goodStream = new ByteArrayInputStream(expected);
        byte[] actual = IOUtilities.inputStreamToBytes(goodStream);
        assertArrayEquals("The byte array returned should match the original data", expected, actual);

        // Edge case: null input should be handled gracefully and return null
        assertNull("Passing a null InputStream should result in null", IOUtilities.inputStreamToBytes(null));
    }
}
