package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

public class IOUtilities_transfer_8_STest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange: create a temporary file with known content
        Path tempPath = Files.createTempFile("ioUtilTest", ".txt");
        File tempFile = tempPath.toFile();
        String expectedContent = "Hello World from IOUtilities.transfer test!";
        Files.write(tempPath, expectedContent.getBytes(StandardCharsets.UTF_8));

        // Act: transfer the file's bytes into a ByteArrayOutputStream
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(tempFile, out);

        // Assert: the output stream now contains exactly the file's content
        String actualContent = out.toString(StandardCharsets.UTF_8.name());
        assertEquals("The transferred content should match the file's content", expectedContent, actualContent);

        // Clean up the temporary file
        Files.deleteIfExists(tempPath);
    }
}
