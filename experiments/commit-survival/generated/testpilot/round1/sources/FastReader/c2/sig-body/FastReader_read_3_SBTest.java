package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.StringReader;

/**
 * Tests for {@link FastReader#read()}.
 */
public class FastReader_read_3_SBTest {

    @Test
    public void testRead() throws IOException {
        // Prepare a FastReader that wraps a simple StringReader.
        FastReader reader = new FastReader(new StringReader("ABC"));

        // Verify that characters are read in order.
        assertEquals('A', reader.read());
        assertEquals('B', reader.read());
        assertEquals('C', reader.read());

        // Verify that end‑of‑stream is reported as -1.
        assertEquals(-1, reader.read());

        // Close the reader – this should set the internal 'in' field to null.
        reader.close();

        // After closing, any further read must throw an IOException with the expected message.
        try {
            reader.read();
            fail("Expected IOException because the FastReader stream is closed.");
        } catch (IOException e) {
            assertEquals("FastReader stream is closed.", e.getMessage());
        }
    }
}
