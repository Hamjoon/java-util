package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Fixed test for {@link IOUtilities#transfer(java.io.File, java.io.OutputStream)}.
 * <p>
 * The original test used a Mockito spy on {@link ByteArrayOutputStream}.  In recent
 * versions of Mockito the spy does not correctly delegate the {@code write} calls,
 * resulting in an empty output buffer and a failing assertion.  This version replaces
 * the spy with a small delegating {@code TestOutputStream} that records calls to
 * {@code flush()} and {@code close()} while still forwarding all data to an internal
 * {@link ByteArrayOutputStream}.  This guarantees that the transferred bytes are
 * captured correctly and that the contract (do not close the supplied stream) can be
 * verified without relying on Mockito.
 */
public class IOUtilities_transfer_8_SDTest {

    /** Simple delegating OutputStream that records flush/close calls. */
    private static final class TestOutputStream extends OutputStream {
        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private boolean flushed = false;
        private boolean closed = false;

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
            flushed = true;
            delegate.flush();
        }

        @Override
        public void close() throws IOException {
            closed = true;
            // Do NOT close the delegate to keep the data accessible for assertions
        }

        /** Returns the bytes that have been written. */
        byte[] toByteArray() {
            return delegate.toByteArray();
        }

        /** Whether {@code flush()} was invoked. */
        boolean isFlushed() {
            return flushed;
        }

        /** Whether {@code close()} was invoked. */
        boolean isClosed() {
            return closed;
        }
    }

    @Test
    public void testTransfer() throws Exception {
        // Arrange: create a temporary file with known content
        Path tempPath = Files.createTempFile("ioUtilTest", ".txt");
        byte[] expected = "Hello World – 12345".getBytes("UTF-8");
        Files.write(tempPath, expected, StandardOpenOption.WRITE);
        // Ensure the file is removed after the test
        tempPath.toFile().deleteOnExit();

        // Use the delegating TestOutputStream to capture data and verify interactions
        TestOutputStream testOut = new TestOutputStream();

        // Act: transfer the file contents to the test output stream
        IOUtilities.transfer(tempPath.toFile(), testOut);

        // Assert: the bytes written match the original file content
        assertArrayEquals(
                "The transferred bytes must equal the source file bytes",
                expected,
                testOut.toByteArray()
        );

        // Verify that flush() was called exactly once
        assertTrue("flush() should have been called", testOut.isFlushed());

        // Verify that close() was never called (the contract says it should not be closed)
        assertFalse("close() must not be called by IOUtilities.transfer", testOut.isClosed());
    }
}
