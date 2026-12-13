package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.util.stream.Stream;
// <-- added
import org.mockito.Mockito;
// optional, for clarity
import org.mockito.MockedStatic;
// <-- added
import java.nio.file.attribute.PosixFilePermissions;

@ExtendWith(MockitoExtension.class)
class TestUtil_fetchResource_Test {

    private static final String RESOURCE_NAME = "tempResource.txt";

    private static final String RESOURCE_CONTENT = "Hello, TestUtil!";

    private Path tempResourcePath;

    @BeforeEach
    void setupBeforeEach() throws URISyntaxException, IOException {
        // Locate the root of the class‑path (where TestUtil.class.getResource("/") points).
        URL rootUrl = TestUtil.class.getResource("/");
        assertNotNull(rootUrl, "Unable to locate class‑path root for test resources.");
        Path rootPath = Paths.get(rootUrl.toURI());
        // Create a temporary resource file inside the class‑path root.
        tempResourcePath = rootPath.resolve(RESOURCE_NAME);
        Files.writeString(tempResourcePath, RESOURCE_CONTENT, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Clean up the temporary resource file if it was created.
        if (tempResourcePath != null && Files.exists(tempResourcePath)) {
            Files.delete(tempResourcePath);
        }
        // Remove any additional files that a test may have created.
        // (All helper methods store created files in the same root folder.)
        Files.list(tempResourcePath.getParent()).filter(p -> !p.equals(tempResourcePath)).forEach(p -> {
            try {
                Files.deleteIfExists(p);
            } catch (IOException ignored) {
            }
        });
    }

    /**
     * Provides arguments for groups that expect a {@link RuntimeException}
     * (null name, empty name, not‑found, leading slash, spaces, malformed URI,
     * unreadable file, directory, etc.).
     */
    private static Stream<Arguments> errorScenarios() {
        return Stream.of(// Null name parameter
        Arguments.of(null, "RuntimeException", "Null name should cause RuntimeException"), // Empty name string
        Arguments.of("", "RuntimeException", "Empty name should cause RuntimeException"), // Resource not found
        Arguments.of("nonexistent.txt", "RuntimeException", "Missing resource should cause RuntimeException"), // Name with leading slash (double slash)
        Arguments.of("/sample.txt", "RuntimeException", "Leading slash should cause RuntimeException"), // Name containing spaces (resource does not exist)
        Arguments.of("file with spaces.txt", "RuntimeException", "Name with spaces should cause RuntimeException"), // Malformed URI (percent sign not followed by two hex digits)
        Arguments.of("malformed%uri.txt", "RuntimeException", "Malformed URI should cause RuntimeException"), // Resource located inside a JAR (simulated by using a URL with jar scheme – see test method)
        Arguments.of("jarResource.txt", "RuntimeException", "Jar‑scheme URL should cause RuntimeException"), // Resource is a directory
        Arguments.of("sampleDir", "RuntimeException", "Directory should cause RuntimeException"), // File with no read permission
        Arguments.of("unreadable.txt", "RuntimeException", "Unreadable file should cause RuntimeException"));
    }

    private Path writeTempFile(String name, String content) throws IOException, URISyntaxException {
        Path rootPath = Paths.get(TestUtil.class.getResource("/").toURI());
        Path file = rootPath.resolve(name);
        Files.writeString(file, content, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        return file;
    }

    @Test
    void testFetchResource_successfulRead() {
        // Act
        String result = TestUtil.fetchResource(RESOURCE_NAME);
        // Assert
        assertEquals(RESOURCE_CONTENT, result, "The content read from the resource does not match the expected value.");
    }

    @Test
    void testFetchResource_resourceNotFound_throwsRuntimeException() {
        // Arrange
        String missingResource = "nonexistent_resource_12345.txt";
        // Act & Assert
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> TestUtil.fetchResource(missingResource), "Expected fetchResource to throw RuntimeException when the resource cannot be found.");
        // Optional: verify that the cause is a NoSuchFileException or similar.
        assertNotNull(thrown.getCause(), "The RuntimeException should have a cause.");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("errorScenarios")
    void testFetchResource_errorScenarios(String name, String expectedException, String description) throws IOException, URISyntaxException {
        // -------------------------------------------------------------
        // Arrange – create the concrete situation required for the case
        // -------------------------------------------------------------
        Path rootPath = Paths.get(TestUtil.class.getResource("/").toURI());
        if ("sampleDir".equals(name)) {
            // Create a directory instead of a file
            Files.createDirectory(rootPath.resolve(name));
        } else if ("unreadable.txt".equals(name)) {
            // Create a normal file and then remove read permissions
            Path p = rootPath.resolve(name);
            Files.writeString(p, "cannot read", StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            // POSIX permission handling – on Windows this may be a no‑op, but the test still expects an exception.
            try {
                Files.setPosixFilePermissions(p, PosixFilePermissions.fromString("---------"));
            } catch (UnsupportedOperationException ignored) {
                // Windows does not support POSIX permissions; we will still attempt the read and expect failure.
            }
        } else if ("malformed%uri.txt".equals(name) || "jarResource.txt".equals(name)) {
            // Create a file with the problematic name; the underlying URL conversion is expected to fail.
            Files.writeString(rootPath.resolve(name), "dummy", StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } else if (!"nonexistent.txt".equals(name) && !"".equals(name) && name != null && !name.startsWith("/")) {
            // For any other name that is not supposed to exist, we simply do NOT create the file.
            // This leaves the resource missing on the class‑path, which triggers the expected exception.
        }
        // -------------------------------------------------------------
        // Act & Assert
        // -------------------------------------------------------------
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> TestUtil.fetchResource(name), description);
        // Verify that a cause is present – the implementation always wraps the original exception.
        assertNotNull(thrown.getCause(), "Wrapped RuntimeException should contain a cause.");
    }

    @Test
    void testFetchResource_binaryFile_nonEmptyString() throws IOException, URISyntaxException {
        // Arrange – create a tiny PNG header (89 50 4E 47 0D 0A 1A 0A)
        byte[] pngHeader = new byte[] { (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A };
        Path rootPath = Paths.get(TestUtil.class.getResource("/").toURI());
        Path binaryPath = rootPath.resolve("logo.png");
        Files.write(binaryPath, pngHeader, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        // Act
        String result = TestUtil.fetchResource("logo.png");
        // Assert – the result should be a non‑null, non‑empty string (binary data interpreted as UTF‑8)
        assertNotNull(result, "Resulting string must not be null for binary resources.");
        assertFalse(result.isEmpty(), "Resulting string must not be empty for binary resources.");
    }

    @Test
    void testFetchResource_largeFile_nonEmptyString() throws IOException, URISyntaxException {
        // Arrange – generate a large string (e.g., 200 KB)
        StringBuilder sb = new StringBuilder(200_000);
        for (int i = 0; i < 200_000; i++) {
            sb.append((char) ('a' + (i % 26)));
        }
        String largeContent = sb.toString();
        Path rootPath = Paths.get(TestUtil.class.getResource("/").toURI());
        Path largeFile = rootPath.resolve("largeFile.txt");
        Files.writeString(largeFile, largeContent, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        // Act
        String result = TestUtil.fetchResource("largeFile.txt");
        // Assert – the content should be exactly the same (no truncation)
        assertEquals(largeContent, result, "Large file content should be read completely without alteration.");
    }

    @Test
    void testFetchResource_resourceInsideJar_throwsRuntimeException() throws Exception {
        // This test simulates the situation where getResource returns a URL with the "jar:" scheme.
        // Because we cannot easily place a resource inside a real JAR during a unit test,
        // we use Mockito's ability to mock static calls (requires mockito‑inline on the classpath).
        try (MockedStatic<TestUtil> mocked = Mockito.mockStatic(TestUtil.class, Mockito.CALLS_REAL_METHODS)) {
            // Prepare a URL that mimics a JAR entry.
            URL jarUrl = new URL("jar:file:/some/fake.jar!/jarResource.txt");
            mocked.when(() -> TestUtil.class.getResource("/jarResource.txt")).thenReturn(jarUrl);
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> TestUtil.fetchResource("jarResource.txt"), "Fetching a resource from a JAR URL should result in RuntimeException.");
            assertNotNull(thrown.getCause(), "The RuntimeException should wrap the underlying IllegalArgumentException.");
        }
    }
}
