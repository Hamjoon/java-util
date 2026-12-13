package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.Reader;
import java.io.IOException;

/**
 * Tests the {@link FastReader#close()} method.
 */
public class FastReader_close_5_STest {

    @Test
    public void testClose() throws Exception {
        // A simple Reader that records whether close() has been invoked.
        class TestReader extends Reader {
            boolean closed = false;

            @Override
            public int read(char[] cbuf, int off, int len) {
                // No data – behave like an empty stream.
                return -1;
            }

            @Override
            public void close() throws IOException {
                closed = true;
            }
        }

        TestReader testReader = new TestReader();

        // FastReader's constructor requires a Reader and two int parameters (buffer size and read‑ahead limit).
        // The exact values are not important for this test; we just need valid arguments.
        FastReader fastReader = new FastReader(testReader, 1024, 0);

        // Verify the underlying reader has not been closed yet.
        assertFalse("Reader should be open before FastReader.close()", testReader.closed);

        // Close the FastReader.
        fastReader.close();

        // The underlying reader must now be closed.
        assertTrue("Reader should be closed after FastReader.close()", testReader.closed);

        // After closing, any further read attempt should result in an IOException.
        try {
            fastReader.read();
            fail("Expected IOException when reading after FastReader has been closed");
        } catch (IOException expected) {
            // Expected path – the FastReader correctly propagates the closed state.
        }
    }
}
