package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link IOUtilities#transfer(File, OutputStream)}.
 */
public class IOUtilities_transfer_8_SBUTest {

    /**
     * Simple {@link OutputStream} that records whether {@code flush()} was called.
     */
    private static final class FlushRecordingOutputStream extends ByteArrayOutputStream {
        private boolean flushed = false;

        @Override
        public void flush() throws IOException {
            super.flush();
            flushed = true;
        }

        public boolean isFlushed() {
            return flushed;
        }
    }

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with known content.
        Path tempFile = Files.createTempFile("ioUtilTest", ".dat");
        byte[] expected = "Hello, IOUtilities!".getBytes(StandardCharsets.UTF_8);
        Files.write(tempFile, expected);

        // Use the custom OutputStream that records flush calls.
        FlushRecordingOutputStream out = new FlushRecordingOutputStream();

        // ----- Act -----------------------------------------------------------
        // Transfer the file to the output stream.
        IOUtilities.transfer(tempFile.toFile(), out);

        // ----- Assert --------------------------------------------------------
        // Verify that the output stream was flushed exactly once.
        assertTrue("OutputStream.flush() should have been called", out.isFlushed());

        // Verify that the bytes written match the file's content.
        assertArrayEquals(
                "The transferred bytes must equal the source file bytes",
                expected,
                out.toByteArray()
        );

        // ----- Additional scenario: missing file ----------------------------
        // Attempt to transfer a non‑existent file and expect an IOException.
        File missing = new File(tempFile.getParent().toFile(),
                "nonexistent_" + System.nanoTime());
        try {
            IOUtilities.transfer(missing, out);
            fail("Expected IOException when transferring a non‑existent file");
        } catch (IOException e) {
            // The message should indicate that the file does not exist.
            assertThat(e.getMessage(), Matchers.containsString("No such file"));
        } finally {
            // Clean up the temporary file.
            Files.deleteIfExists(tempFile);
        }
    }
}
