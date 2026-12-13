package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.file.*;
import java.net.URL;
import java.io.IOException;

/**
 * Tests the {@code TestUtil.fetchResource(String)} method.
 * <p>
 * The test creates a temporary text file in the root of the class‑path (the same location
 * that {@code TestUtil.class.getResource("/")} points to), writes a known string to it,
 * invokes {@code fetchResource} and verifies that the returned content matches the
 * original string. The temporary file is deleted after the assertion.
 * </p>
 */
public class TestUtil_fetchResource_3_SBTest {

    @Test
    public void testFetchResource() throws Exception {
        // Arrange – create a temporary resource file in the class‑path root
        URL rootUrl = TestUtil.class.getResource("/");
        assertNotNull("Unable to locate class‑path root for TestUtil", rootUrl);
        Path rootPath = Paths.get(rootUrl.toURI());

        String fileName = "temp-test-resource.txt";
        Path tempFile = rootPath.resolve(fileName);
        String expectedContent = "JUnit4 test content – " + System.nanoTime();

        try {
            Files.writeString(tempFile, expectedContent, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

            // Act – fetch the resource using the method under test
            String actualContent = TestUtil.fetchResource(fileName);

            // Assert – the content read must be exactly what we wrote
            assertEquals("Content read from resource does not match expected", expectedContent, actualContent);
        } finally {
            // Clean‑up – ensure the temporary file does not linger
            try {
                Files.deleteIfExists(tempFile);
            } catch (IOException ignored) {
                // Ignored – test cleanup failure should not mask original test result
            }
        }
    }
}
