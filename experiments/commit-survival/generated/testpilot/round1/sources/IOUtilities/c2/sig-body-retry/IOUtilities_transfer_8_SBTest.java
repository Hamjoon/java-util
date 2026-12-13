package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.io.File;

/**
 * Tests for {@link IOUtilities#transfer(File, OutputStream)}.
 */
public class IOUtilities_transfer_8_SBTest {

    /**
     * Simple OutputStream that delegates all write operations to an internal {@link ByteArrayOutputStream}
     * and records how many times {@link #flush()} has been called.
     */
    private static final class FlushCountingOutputStream extends OutputStream {
        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private int flushCount = 0;

        @Override
        public void write(int b) throws IOException {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            delegate.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            flushCount++;
            delegate.flush();
        }

        public byte[] toByteArray() {
            return delegate.toByteArray();
        }

        public int getFlushCount() {
            return flushCount;
        }
    }

    @Test
    public void testTransfer() throws Exception {
        // Arrange: create a temporary file with known content
        byte[] expected = "Hello, world! – testing IOUtilities.transfer".getBytes(StandardCharsets.UTF_8);
        File tempFile = File.createTempFile("ioUtilitiesTest", ".tmp");
        tempFile.deleteOnExit();
        Files.write(tempFile.toPath(), expected);

        // Use a custom OutputStream that records flush calls
        FlushCountingOutputStream countingOut = new FlushCountingOutputStream();

        // Act: transfer the file contents to the output stream
        IOUtilities.transfer(tempFile, countingOut);

        // Assert: the output stream received exactly the file's bytes
        assertArrayEquals(
                "The transferred bytes should match the file content",
                expected,
                countingOut.toByteArray()
        );

        // Verify that flush() was called exactly once (as required by the implementation)
        assertEquals(
                "flush() should be called exactly once",
                1,
                countingOut.getFlushCount()
        );
    }
}
