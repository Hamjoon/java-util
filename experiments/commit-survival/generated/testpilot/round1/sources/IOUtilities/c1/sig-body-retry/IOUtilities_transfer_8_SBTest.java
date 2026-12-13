package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Tests for {@link IOUtilities#transfer(File, OutputStream)}.
 */
public class IOUtilities_transfer_8_SBTest {

    /**
     * Simple {@link OutputStream} wrapper that records how many times {@code flush()}
     * is invoked while delegating all write operations to an internal {@link ByteArrayOutputStream}.
     */
    private static final class FlushRecordingOutputStream extends OutputStream {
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

        /** Returns the data that has been written to this stream. */
        public byte[] toByteArray() {
            return delegate.toByteArray();
        }

        /** Returns how many times {@code flush()} has been called. */
        public int getFlushCount() {
            return flushCount;
        }
    }

    @Test
    public void testTransfer() throws Exception {
        // Arrange – create a temporary file with known content
        java.io.File tempFile = java.io.File.createTempFile("ioUtilTest", ".txt");
        tempFile.deleteOnExit();
        byte[] expected = "Hello, Cedar!".getBytes(StandardCharsets.UTF_8);
        Files.write(tempFile.toPath(), expected);

        // Use a custom OutputStream that records flush calls
        FlushRecordingOutputStream recordingOut = new FlushRecordingOutputStream();

        // Act – transfer the file contents to the output stream
        IOUtilities.transfer(tempFile, recordingOut);

        // Assert – the output stream received exactly the file's bytes
        assertArrayEquals(
                "The transferred bytes must match the file content",
                expected,
                recordingOut.toByteArray()
        );

        // Verify that flush() was called exactly once (the method always flushes)
        assertEquals(
                "IOUtilities.transfer should flush the OutputStream exactly once",
                1,
                recordingOut.getFlushCount()
        );

        // The method does NOT close the provided OutputStream; writing after transfer should succeed
        try {
            recordingOut.write("extra".getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            fail("OutputStream should remain open after transfer, but an exception was thrown: " + e);
        }
    }
}
