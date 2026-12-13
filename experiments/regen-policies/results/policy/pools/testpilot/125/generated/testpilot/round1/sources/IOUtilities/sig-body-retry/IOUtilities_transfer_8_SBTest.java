package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link IOUtilities#transfer(File, OutputStream)}.
 */
public class IOUtilities_transfer_8_SBTest {

    /**
     * Simple {@link OutputStream} implementation that records all written bytes
     * and counts how many times {@link #flush()} is invoked.
     */
    private static final class RecordingOutputStream extends OutputStream {
        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private int flushCount = 0;

        @Override
        public void write(int b) {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) {
            delegate.write(b, off, len);
        }

        @Override
        public void flush() {
            flushCount++;
        }

        byte[] toByteArray() {
            return delegate.toByteArray();
        }

        int getFlushCount() {
            return flushCount;
        }
    }

    @Test
    public void testTransfer() throws Exception {
        // Arrange: create a temporary file with known content
        Path tempPath = Files.createTempFile("ioUtilTest", ".txt");
        byte[] expected = "Hello World – 12345".getBytes(StandardCharsets.UTF_8);
        Files.write(tempPath, expected);
        File tempFile = tempPath.toFile();

        // Use the custom RecordingOutputStream to capture data and verify flush()
        RecordingOutputStream out = new RecordingOutputStream();

        try {
            // Act: invoke the method under test
            IOUtilities.transfer(tempFile, out);
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempPath);
        }

        // Assert: the output stream received exactly the file's bytes
        assertArrayEquals(
                "The transferred bytes must match the source file",
                expected,
                out.toByteArray()
        );

        // Verify that flush() was called exactly once (as IOUtilities is expected to flush in a finally block)
        assertEquals("flush() should be called exactly once", 1, out.getFlushCount());
    }
}
