package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Tests the {@code TestUtil.fetchResource(String)} method.
 */
public class TestUtil_fetchResource_3_SBTest {

    @Test
    public void testFetchResource() throws IOException {
        // Determine the root of the class‑path where TestUtil resides.
        URL rootUrl = TestUtil.class.getProtectionDomain().getCodeSource().getLocation();
        Path rootPath = Path.of(rootUrl.getPath());

        // Create a temporary resource file in that directory.
        String resourceName = "tempResource.txt";
        Path resourcePath = rootPath.resolve(resourceName);
        String expectedContent = "JUnit‑4 test content – 12345";

        // Write the content to the file, ensuring the file is removed afterwards.
        Files.writeString(resourcePath, expectedContent, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        try {
            // Invoke the method under test.
            String actualContent = TestUtil.fetchResource(resourceName);

            // Verify that the content read matches what we wrote.
            assertEquals("The fetched resource content should match the written content.", expectedContent, actualContent);
        } finally {
            // Clean up the temporary file regardless of test outcome.
            Files.deleteIfExists(resourcePath);
        }
    }
}
