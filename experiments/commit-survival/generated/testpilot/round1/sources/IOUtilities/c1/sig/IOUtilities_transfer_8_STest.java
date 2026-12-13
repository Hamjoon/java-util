package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class IOUtilities_transfer_8_STest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange: create a temporary file with known content
        Path tempPath = Files.createTempFile("ioUtilTest", ".txt");
        File tempFile = tempPath.toFile();
        byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(expected);
        }

        // Act: transfer the file's contents to a ByteArrayOutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        IOUtilities.transfer(tempFile, baos);

        // Assert: the output stream now contains exactly the file's bytes
        byte[] actual = baos.toByteArray();
        assertArrayEquals("The transferred bytes should match the file content", expected, actual);

        // Clean‑up
        Files.deleteIfExists(tempPath);
    }
}
