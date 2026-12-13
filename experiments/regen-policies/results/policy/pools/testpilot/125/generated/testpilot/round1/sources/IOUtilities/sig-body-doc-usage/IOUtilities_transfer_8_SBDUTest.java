package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class IOUtilities_transfer_8_SBDUTest {

    /**
     * Verifies that {@link IOUtilities#transfer(File, OutputStream)} copies the exact bytes from the source
     * file to the destination stream, flushes the stream, and does **not** close it.
     */
    @Test
    public void testTransfer() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Create a temporary file with known content
        Path tempPath = Files.createTempFile("ioUtilitiesTest", ".txt");
        byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        Files.write(tempPath, expected);
        File sourceFile = tempPath.toFile();

        // Custom OutputStream that records flush/close calls and stores written bytes
        class RecordingOutputStream extends OutputStream {
            private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
            boolean flushed = false;
            boolean closed = false;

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
                // delegate.flush() is a no‑op for ByteArrayOutputStream but we call it for completeness
                delegate.flush();
            }

            @Override
            public void close() throws IOException {
                closed = true;
                delegate.close();
            }

            byte[] toByteArray() {
                return delegate.toByteArray();
            }
        }

        RecordingOutputStream out = new RecordingOutputStream();

        // ----- act -----------------------------------------------------------
        IOUtilities.transfer(sourceFile, out);

        // ----- assert ---------------------------------------------------------
        // 1. The bytes written to the OutputStream must match the file content
        assertArrayEquals("The transferred bytes must be identical to the source file content",
                expected, out.toByteArray());

        // 2. The OutputStream must have been flushed
        assertTrue("The OutputStream should have been flushed after transfer", out.flushed);

        // 3. The OutputStream must NOT have been closed by the utility method
        assertFalse("The OutputStream must remain open after transfer", out.closed);

        // 4. The source file should still exist (transfer does not delete it)
        assertTrue("The source file must still exist after transfer", sourceFile.exists());

        // Cleanup the temporary file
        Files.deleteIfExists(tempPath);
    }
}
