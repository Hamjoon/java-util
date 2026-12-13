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
        // ----- Normal case: verify that the bytes read from the stream match the original data -----
        byte[] original = "Hello, world!".getBytes(StandardCharsets.UTF_8);
        InputStream normalStream = new ByteArrayInputStream(original);
        byte[] fromMethod = IOUtilities.inputStreamToBytes(normalStream);
        assertArrayEquals("The byte array returned should be identical to the source data", original, fromMethod);

        // ----- Edge case: passing a null InputStream should result in a null return (method catches Exception) -----
        byte[] fromNull = IOUtilities.inputStreamToBytes(null);
        assertNull("When a null InputStream is supplied the method should return null", fromNull);
    }
}
