package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;

public class IOUtilities_inputStreamToBytes_14_SBTest {

    @Test
    public void testInputStreamToBytes() {
        // ----- Normal operation -----
        byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes();
        InputStream normalStream = new ByteArrayInputStream(expected);
        byte[] actual = IOUtilities.inputStreamToBytes(normalStream);
        assertArrayEquals("The byte array returned should match the input stream content", expected, actual);

        // ----- Null argument handling -----
        try {
            IOUtilities.inputStreamToBytes(null);
            fail("Expected an IllegalArgumentException when input stream is null");
        } catch (Exception e) {
            // The utility uses Convention.throwIfNull which throws IllegalArgumentException
            assertTrue("Exception should be IllegalArgumentException", e instanceof IllegalArgumentException);
            assertEquals("Inputstream cannot be null", e.getMessage());
        }
    }
}
