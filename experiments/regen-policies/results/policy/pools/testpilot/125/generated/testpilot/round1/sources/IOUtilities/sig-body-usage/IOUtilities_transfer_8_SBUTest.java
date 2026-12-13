package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with known content.
        Path tempFile = Files.createTempFile("ioUtilTest", ".dat");
        byte[] expected = "Hello, IOUtilities!".getBytes(StandardCharsets.UTF_8);
        Files.write(tempFile, expected);

        // Spy on a ByteArrayOutputStream to verify that flush() is invoked.
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        OutputStream spyOut = Mockito.spy(realOut);

        // ----- Act -----------------------------------------------------------
        // Transfer the file to the spied output stream.
        IOUtilities.transfer(tempFile.toFile(), spyOut);

        // ----- Assert --------------------------------------------------------
        // Verify that the output stream was flushed exactly once.
        Mockito.verify(spyOut, Mockito.times(1)).flush();

        // Verify that the bytes written match the file's content.
        assertArrayEquals("The transferred bytes must equal the source file bytes",
                expected, realOut.toByteArray());

        // ----- Additional scenario: missing file ----------------------------
        // Attempt to transfer a non‑existent file and expect an IOException.
        File missing = new File(tempFile.getParent().toFile(),
                "nonexistent_" + System.nanoTime());
        try {
            IOUtilities.transfer(missing, spyOut);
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
