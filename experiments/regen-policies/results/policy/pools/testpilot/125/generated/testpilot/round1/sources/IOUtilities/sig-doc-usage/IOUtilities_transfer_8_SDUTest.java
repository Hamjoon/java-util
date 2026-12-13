package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link IOUtilities#transfer(File, OutputStream)}.
 */
public class IOUtilities_transfer_8_SDUTest {

    /**
     * Verifies that the method copies the exact bytes from the source file to the
     * destination OutputStream, flushes the stream, and does **not** close it.
     */
    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with known content.
        Path tempPath = Files.createTempFile("ioUtilTest", ".txt");
        byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        Files.write(tempPath, expected);
        File sourceFile = tempPath.toFile();

        // Custom OutputStream that records whether close() was called.
        class RecordingOutputStream extends OutputStream {
            private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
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
                delegate.flush();
            }

            @Override
            public void close() throws IOException {
                closed = true;               // we *do* call super.close() to keep semantics
                super.close();
            }

            byte[] toByteArray() {
                return delegate.toByteArray();
            }

            boolean isClosed() {
                return closed;
            }
        }

        RecordingOutputStream out = new RecordingOutputStream();

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(sourceFile, out);

        // ----- Assert --------------------------------------------------------
        // 1. The output stream must contain exactly the same bytes as the source file.
        assertArrayEquals("Transferred bytes differ from source file bytes", expected, out.toByteArray());

        // 2. The stream must not have been closed by the utility method.
        assertFalse("IOUtilities.transfer should not close the OutputStream", out.isClosed());

        // 3. The stream must still be usable after the transfer (e.g., we can write more data).
        byte[] extra = " extra".getBytes("UTF-8");
        out.write(extra);
        out.flush();

        byte[] combined = new byte[expected.length + extra.length];
        System.arraycopy(expected, 0, combined, 0, expected.length);
        System.arraycopy(extra, 0, combined, expected.length, extra.length);

        assertArrayEquals("OutputStream should still accept data after transfer", combined, out.toByteArray());

        // Clean up temporary file.
        Files.deleteIfExists(tempPath);
    }
}
