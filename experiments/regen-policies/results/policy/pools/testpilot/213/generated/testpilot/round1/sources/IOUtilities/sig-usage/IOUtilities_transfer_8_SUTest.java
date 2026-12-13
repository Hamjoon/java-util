package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link IOUtilities#transfer(File, java.io.OutputStream)}.
 */
public class IOUtilities_transfer_8_SUTest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange: create a temporary file with known content
        byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        Path tempPath = Files.createTempFile("io_utilities_test", ".txt");
        File tempFile = tempPath.toFile();
        Files.write(tempPath, expected);
        tempFile.deleteOnExit();

        // Act: transfer the file's bytes into a ByteArrayOutputStream
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(tempFile, out);

        // Assert: the output stream contains exactly the same bytes as the file
        byte[] actual = out.toByteArray();
        assertArrayEquals("The transferred bytes should match the file content", expected, actual);
    }
}
