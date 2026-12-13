package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.util.Arrays;

import static org.junit.Assert.*;

public class IOUtilities_transfer_8_SUTest {

    @Test
    public void testTransfer() throws Exception {
        // Arrange: create a temporary file with known content
        byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        File tempFile = Files.createTempFile("io_utilities_test", ".tmp").toFile();
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(expected);
        }

        // Act: transfer the file's contents to a ByteArrayOutputStream
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(tempFile, out);
        byte[] actual = out.toByteArray();

        // Assert: the transferred bytes match the original file content
        assertArrayEquals("Transferred bytes should be identical to file content", expected, actual);
        assertTrue("ByteArrayOutputStream should contain the same number of bytes",
                actual.length == expected.length);
        assertTrue("Content equality check via Arrays.equals", Arrays.equals(expected, actual));

        // Clean up
        assertTrue("Temporary file should be deleted", tempFile.delete());
    }
}
