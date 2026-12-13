package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class IOUtilities_transfer_8_SBUTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with known content
        Path tempFile = Files.createTempFile("ioUtilTest", ".txt");
        byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        Files.write(tempFile, expected);

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(tempFile.toFile(), out);

        // ----- Assert --------------------------------------------------------
        // The output stream must contain exactly the file's bytes
        assertArrayEquals("Output stream should contain the file's data", expected, out.toByteArray());

        // The output stream must remain open after the call – we can write more data
        byte[] extra = "extra".getBytes(StandardCharsets.UTF_8);
        out.write(extra);
        byte[] combined = new byte[expected.length + extra.length];
        System.arraycopy(expected, 0, combined, 0, expected.length);
        System.arraycopy(extra, 0, combined, expected.length, extra.length);
        assertArrayEquals("Output stream should still be writable after transfer", combined, out.toByteArray());

        // ----- Null‑argument validation ---------------------------------------
        try {
            IOUtilities.transfer((File) null, out);
            fail("Expected IllegalArgumentException when file argument is null");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        try {
            IOUtilities.transfer(tempFile.toFile(), (OutputStream) null);
            fail("Expected IllegalArgumentException when output stream argument is null");
        } catch (IllegalArgumentException ignored) {
            // expected
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempFile);
        }
    }
}
