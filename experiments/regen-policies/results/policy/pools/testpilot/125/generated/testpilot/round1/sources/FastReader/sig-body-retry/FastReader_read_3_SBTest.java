package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.StringReader;

public class FastReader_read_3_SBTest {

    @Test
    public void testRead() throws Exception {
        // FastReader's public constructor requires a Reader plus two int parameters
        // (buffer size and push‑back buffer size). Use reasonable defaults.
        FastReader fr = new FastReader(new StringReader("XYZ"), 1024, 0);

        // Verify sequential reads return the correct character codes
        assertEquals('X', fr.read());
        assertEquals('Y', fr.read());
        assertEquals('Z', fr.read());

        // Verify end‑of‑stream returns -1
        assertEquals(-1, fr.read());

        // Close the reader and ensure subsequent read throws the expected IOException
        fr.close();
        try {
            fr.read();
            fail("Expected IOException when reading from a closed FastReader");
        } catch (IOException e) {
            assertEquals("FastReader stream is closed.", e.getMessage());
        }
    }
}
