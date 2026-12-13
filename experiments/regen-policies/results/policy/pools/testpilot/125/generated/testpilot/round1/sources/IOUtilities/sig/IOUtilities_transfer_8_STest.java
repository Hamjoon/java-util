package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class IOUtilities_transfer_8_STest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange: create a temporary file with known content
        File tempFile = Files.createTempFile("ioUtilitiesTest", ".txt").toFile();
        tempFile.deleteOnExit(); // ensure cleanup in case of test failure

        byte[] expectedBytes = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(expectedBytes);
        }

        // Act: transfer the file's contents to a ByteArrayOutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        IOUtilities.transfer(tempFile, baos);

        // Assert: the output stream contains exactly the same bytes as the file
        byte[] actualBytes = baos.toByteArray();
        assertArrayEquals("The transferred bytes should match the file content", expectedBytes, actualBytes);

        // Additional sanity check: the output stream should still be open (no exception on further writes)
        baos.write("extra".getBytes("UTF-8"));
        byte[] extended = baos.toByteArray();
        assertEquals("Extended length should be original + 5", expectedBytes.length + 5, extended.length);
    }
}
