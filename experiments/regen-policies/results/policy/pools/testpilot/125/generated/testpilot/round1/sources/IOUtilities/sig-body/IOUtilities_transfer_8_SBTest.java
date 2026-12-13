package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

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

    @Test
    public void testTransfer() throws Exception {
        // Arrange: create a temporary file with known content
        Path tempPath = Files.createTempFile("ioUtilTest", ".txt");
        byte[] expected = "Hello World – 12345".getBytes(StandardCharsets.UTF_8);
        Files.write(tempPath, expected);
        File tempFile = tempPath.toFile();

        // Use a spied ByteArrayOutputStream to capture data and verify flush()
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        OutputStream out = Mockito.spy(realOut);

        try {
            // Act: invoke the method under test
            IOUtilities.transfer(tempFile, out);
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempPath);
        }

        // Assert: the output stream received exactly the file's bytes
        assertArrayEquals("The transferred bytes must match the source file", expected, realOut.toByteArray());

        // Verify that flush() was called exactly once in the finally block
        Mockito.verify(out, Mockito.times(1)).flush();
    }
}
