package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;

/**
 * Tests for {@link IOUtilities#transfer(File, OutputStream)}.
 */
public class IOUtilities_transfer_8_SDUTest {

    @Test
    public void testTransfer() throws Exception {
        // Prepare a temporary file with known content
        File tempFile = File.createTempFile("ioUtilTest", ".txt");
        tempFile.deleteOnExit();
        byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        Files.write(tempFile.toPath(), expected);

        // Custom OutputStream that records writes, flushes and close calls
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
                delegate.flush();
            }

            @Override
            public void close() throws IOException {
                closed = true;
                // Do NOT close the delegate to allow inspection after the test
            }

            byte[] getBytes() {
                return delegate.toByteArray();
            }
        }

        RecordingOutputStream out = new RecordingOutputStream();

        // Perform the transfer
        IOUtilities.transfer(tempFile, out);

        // Verify that the bytes written match the file content
        assertArrayEquals("Transferred bytes must equal source file bytes", expected, out.getBytes());

        // Verify that the stream was flushed but not closed
        assertTrue("OutputStream should have been flushed", out.flushed);
        assertFalse("OutputStream should NOT have been closed by IOUtilities.transfer", out.closed);
    }
}
