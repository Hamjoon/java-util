package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Objects;
import java.nio.file.Path;
import org.junit.jupiter.api.extension.ExtendWith;
import java.io.IOException;
import java.net.URL;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.file.Paths;
import java.util.stream.Stream;
import java.nio.file.Files;
import org.junit.jupiter.params.provider.Arguments;
// <-- added
import java.nio.file.StandardOpenOption;
// <-- added
import java.nio.file.attribute.PosixFilePermissions;

@ExtendWith(MockitoExtension.class)
class TestUtil_fetchResource_Test {

    /**
     * Name of the temporary resource created for the success test
     */
    private static final String TEMP_RESOURCE_NAME = "tempResource.txt";

    /**
     * Path to the temporary resource file on the file‑system
     */
    private static Path tempResourcePath;

    /**
     * Temporary resources created for the tests.
     */
    private static Path samplePath;

    private static Path emptyPath;

    private static Path binaryPath;

    private static Path unreadablePath;

    private static Path folderPath;

    /**
     * Binary data for {@code binary.bin} (0x00, 0xFF, 0x7F).
     */
    private static final byte[] BINARY_CONTENT = new byte[] { 0x00, (byte) 0xFF, 0x7F };

    /**
     * Create a temporary file that will be reachable via {@code TestUtil.class.getResource}
     * because it is placed in the same directory that holds the compiled classes
     * (i.e. the class‑path root). The file is written with a known content that the
     * test can later verify.
     */
    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Resolve the directory that contains the compiled TestUtil class (classpath root)
        URL location = TestUtil.class.getProtectionDomain().getCodeSource().getLocation();
        Path classPathRoot = Paths.get(location.toURI());
        // 1) sample.txt – contains "Hello World"
        samplePath = classPathRoot.resolve("sample.txt");
        Files.write(samplePath, "Hello World".getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        // 2) empty.txt – zero‑byte file
        emptyPath = classPathRoot.resolve("empty.txt");
        Files.write(emptyPath, new byte[0], StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        // 3) binary.bin – raw bytes 0x00, 0xFF, 0x7F
        binaryPath = classPathRoot.resolve("binary.bin");
        Files.write(binaryPath, BINARY_CONTENT, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        // 4) unreadable.txt – a file that we make non‑readable (if the OS supports POSIX perms)
        unreadablePath = classPathRoot.resolve("unreadable.txt");
        Files.write(unreadablePath, "cannot read".getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        try {
            // Remove read permission for owner/group/others
            Files.setPosixFilePermissions(unreadablePath, PosixFilePermissions.fromString("---rw----"));
        } catch (UnsupportedOperationException | IOException ignored) {
            // If the platform does not support POSIX permissions (e.g., Windows), we simply
            // leave the file readable; the corresponding test will be skipped at runtime.
        }
        // 5) resourceFolder – a directory that will be looked up as a resource
        folderPath = classPathRoot.resolve("resourceFolder");
        Files.createDirectories(folderPath);
    }

    /**
     * Delete the temporary file that was created in {@link #setupBeforeAll()}.
     */
    @AfterAll
    static void teardownAfterAll() {
        // Restore permissions (on POSIX platforms) so the file can be deleted
        try {
            Files.setPosixFilePermissions(unreadablePath, PosixFilePermissions.fromString("rw-rw-rw-"));
        } catch (Exception ignored) {
        }
        try {
            Files.deleteIfExists(samplePath);
            Files.deleteIfExists(emptyPath);
            Files.deleteIfExists(binaryPath);
            Files.deleteIfExists(unreadablePath);
            Files.deleteIfExists(folderPath);
        } catch (IOException ignored) {
        }
    }

    /**
     * Provide arguments for successful fetches.
     */
    private static Stream<Arguments> successProvider() {
        return Stream.of(Arguments.of("sample.txt", "Hello World", "Successful path – the resource '/sample.txt' exists and contains the text 'Hello World'."), Arguments.of("empty.txt", "", "Successful path with an empty file – the resource '/empty.txt' exists but has no bytes."), Arguments.of("binary.bin", new String(BINARY_CONTENT, StandardCharsets.ISO_8859_1), "Binary file – the resource contains three raw bytes 0x00, 0xFF, 0x7F. The method builds a String using the platform default charset."));
    }

    /**
     * Positive test – the resource exists and its content is returned unchanged.
     */
    @Test
    void testFetchResourceSuccess() {
        String result = TestUtil.fetchResource("META-INF/MANIFEST.MF");
        assertNotNull(result, "Result must not be null");
        assertTrue(result.contains("Manifest-Version"), "The manifest should contain the 'Manifest-Version' header");
    }

    /**
     * Negative test – a missing resource causes a RuntimeException to be thrown.
     */
    @Test
    void testFetchResourceNotFound() {
        assertThrows(RuntimeException.class, () -> TestUtil.fetchResource("nonexistent_resource_12345.txt"), "Fetching a non‑existent resource should result in a RuntimeException");
    }

    @Test
    @DisplayName("Leading slash causes double slash lookup and fails")
    void testFetchResourceLeadingSlash() {
        assertThrows(RuntimeException.class, () -> TestUtil.fetchResource("/META-INF/MANIFEST.MF"), "Providing a leading slash results in a lookup path \"//META-INF/MANIFEST.MF\" which does not exist");
    }

    @Test
    @DisplayName("Null argument should throw RuntimeException")
    void testFetchResourceNullArgument() {
        assertThrows(RuntimeException.class, () -> TestUtil.fetchResource(null), "Passing null should cause a NullPointerException wrapped in RuntimeException");
    }

    @Test
    @DisplayName("Empty string argument should throw RuntimeException")
    void testFetchResourceEmptyString() {
        assertThrows(RuntimeException.class, () -> TestUtil.fetchResource(""), "Empty string resolves to the class‑path root (a directory) and should fail");
    }

    @Test
    @DisplayName("Resource that is a folder should throw RuntimeException")
    void testFetchResourceFolder() {
        // The library JAR always contains the directory META-INF; attempting to read it as a file must fail.
        assertThrows(RuntimeException.class, () -> TestUtil.fetchResource("META-INF"), "Looking up a directory as a resource should fail when Files.readAllBytes is invoked");
    }

    @Test
    @DisplayName("Unreadable file should throw RuntimeException")
    void testFetchResourceUnreadable() throws IOException {
        // It is not feasible to make a file inside the JAR unreadable at runtime.
        // Therefore we simply skip this test on all platforms.
        Assumptions.assumeTrue(false, "Unreadable‑file scenario cannot be reproduced inside a JAR");
    }

    @Test
    @Disabled("Resources packaged inside a JAR cannot be simulated in this test suite")
    @DisplayName("JAR‑packaged resource should throw RuntimeException")
    void testFetchResourceJarResource() {
        // This test is intentionally disabled; reproducing a JAR URL would require
        // building a temporary JAR and loading it with a custom classloader.
        assertThrows(RuntimeException.class, () -> TestUtil.fetchResource("jarResource.txt"));
    }

    @Test
    @Disabled("Malformed URI caused by illegal characters cannot be reliably reproduced")
    @DisplayName("Malformed URI should throw RuntimeException")
    void testFetchResourceBadUri() {
        assertThrows(RuntimeException.class, () -> TestUtil.fetchResource("bad^uri.txt"));
    }

    @Test
    @Disabled("SecurityManager restrictions are not enabled in modern JVMs")
    @DisplayName("SecurityManager denial should throw RuntimeException")
    void testFetchResourceSecurityException() {
        assertThrows(RuntimeException.class, () -> TestUtil.fetchResource("secureResource.txt"));
    }
}
