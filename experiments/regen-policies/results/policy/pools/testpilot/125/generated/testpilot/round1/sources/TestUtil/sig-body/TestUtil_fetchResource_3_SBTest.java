package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Tests for {@link TestUtil#fetchResource(String)}.
 */
public class TestUtil_fetchResource_3_SBTest {

    @Test
    public void testFetchResource() throws IOException {
        // Arrange: create a temporary resource file on the class‑path root.
        String resourceName = "tempResource.txt";
        String expectedContent = "Hello, TestUtil!";
        // Locate the root of the class‑path (where TestUtil.class resides).
        URL rootUrl = TestUtil.class.getResource("/");
        assertNotNull("Class‑path root URL should not be null", rootUrl);
        Path rootPath = Paths.get(rootUrl.getPath());
        Path tempFile = rootPath.resolve(resourceName);
        // Ensure any previous leftover is removed.
        Files.deleteIfExists(tempFile);
        // Write the test content.
        Files.write(tempFile, expectedContent.getBytes(StandardCharsets.UTF_8));

        try {
            // Act: fetch the resource using the method under test.
            String actualContent = TestUtil.fetchResource(resourceName);

            // Assert: the content matches what we wrote.
            assertEquals("The fetched resource content should match the expected content",
                         expectedContent, actualContent);
        } finally {
            // Clean up: delete the temporary file regardless of test outcome.
            Files.deleteIfExists(tempFile);
        }
    }
}
