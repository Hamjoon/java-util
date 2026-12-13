package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.Reader;

/**
 * Tests the {@link FastReader#close()} method.
 */
public class FastReader_close_5_STest {

    /**
     * Verifies that {@code FastReader.close()} delegates the close operation to the underlying {@link Reader}
     * and that the underlying reader is indeed closed after the call.
     */
    @Test
    public void testClose() throws IOException {
        // Arrange: a simple Reader that records whether close() was invoked.
        class TrackingReader extends Reader {
            boolean closed = false;

            @Override
            public int read(char[] cbuf, int off, int len) {
                // No data to read; indicate end‑of‑stream.
                return -1;
            }

            @Override
            public void close() {
                closed = true;
            }
        }

        TrackingReader trackingReader = new TrackingReader();

        // FastReader wraps the TrackingReader. Provide reasonable buffer sizes.
        FastReader fastReader = new FastReader(trackingReader, 1024, 0);

        // Pre‑condition: the underlying reader must not be closed yet.
        assertFalse("Underlying reader should be open before FastReader.close()", trackingReader.closed);

        // Act: close the FastReader.
        fastReader.close();

        // Assert: the underlying reader's close() method was called.
        assertTrue("Underlying reader should be closed after FastReader.close()", trackingReader.closed);
    }
}
