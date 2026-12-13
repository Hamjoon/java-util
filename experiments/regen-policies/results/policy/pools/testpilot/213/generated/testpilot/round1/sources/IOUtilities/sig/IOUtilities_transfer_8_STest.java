package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Tests for {@link IOUtilities#transfer(File, java.io.OutputStream)}.
 */
public class IOUtilities_transfer_8_STest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange: create a temporary file with known content
        File tempFile = File.createTempFile("ioUtilitiesTransferTest", ".tmp");
        tempFile.deleteOnExit();
        byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(expected);
        }

        // Act: transfer the file's bytes into a ByteArrayOutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        IOUtilities.transfer(tempFile, baos);

        // Assert: the output stream now contains exactly the same bytes as the file
        byte[] actual = baos.toByteArray();
        assertArrayEquals("Transferred bytes should match the source file bytes", expected, actual);

        // Additional sanity check: the file still exists and its size matches the original data length
        assertTrue("Temp file should still exist after transfer", tempFile.exists());
        assertEquals("File length should equal the number of bytes written", expected.length, Files.size(tempFile.toPath()));
    }
}
