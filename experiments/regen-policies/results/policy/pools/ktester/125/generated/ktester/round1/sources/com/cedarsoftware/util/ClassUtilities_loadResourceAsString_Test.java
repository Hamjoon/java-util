package com.cedarsoftware.util;

import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Paths;
import static org.junit.jupiter.api.Assertions.*;
import java.io.FilePermission;
import java.nio.file.Files;
import java.security.Permission;
import java.util.logging.LoggingPermission;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

// keep the annotation (Mockito not used here but kept for original intent)
// @ExtendWith(MockitoExtension.class)
class ClassUtilities_loadResourceAsString_Test {

    /**
     * The name of a test resource that is placed under
     * src/test/resources/com/cedarsoftware/util/example.txt .
     * The content of the file is the simple text {@code "Hello, ClassUtilities!"}.
     */
    private static final String EXISTING_RESOURCE = "example.txt";

    /**
     * Expected content of {@code example.txt}.  Keeping the expected value in a constant
     * makes the test independent from the actual file encoding – the utility method
     * always uses UTF‑8.
     */
    private static final String EXPECTED_CONTENT = "Hello, ClassUtilities!";

    /* --------------------------------------------------------------
     *  Helper SecurityManager that denies file‑read permission but
     *  allows the reflective and logging permissions required by JUnit.
     * -------------------------------------------------------------- */
    private static class DenyAllSecurityManager extends SecurityManager {

        @Override
        public void checkPermission(Permission perm) {
            // ---- 1. Allow the reflective permissions JUnit needs -----------------
            if (perm instanceof java.lang.reflect.ReflectPermission) {
                // JUnit (and the JVM) frequently asks for "suppressAccessChecks".
                if ("suppressAccessChecks".equals(perm.getName())) {
                    return;
                }
            }
            // ---- 2. Allow runtime permissions that are harmless for the test -----
            if (perm instanceof RuntimePermission) {
                String name = perm.getName();
                // Permissions required for class‑loader and package access.
                if (name.equals("accessDeclaredMembers") || name.equals("createClassLoader") || name.equals("getClassLoader") || name.equals("setContextClassLoader") || name.startsWith("accessClassInPackage.")) {
                    return;
                }
            }
            // ---- 3. Allow logging permission (used by JUnit's internal logger) ---
            if (perm instanceof LoggingPermission) {
                if ("control".equals(perm.getName())) {
                    return;
                }
            }
            // ---- 4. Deny any file‑read permission (this is what the test cares about) ----
            if (perm instanceof FilePermission) {
                String actions = perm.getActions();
                if (actions != null && actions.contains("read")) {
                    throw new SecurityException("Permission denied by DenyAllSecurityManager: " + perm);
                }
            }
            // ---- 5. Everything else – be strict and deny -------------------------
            throw new SecurityException("Permission denied by DenyAllSecurityManager: " + perm);
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            // Delegate to the single‑argument version – the same whitelist applies.
            checkPermission(perm);
        }
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Reset a possible custom SecurityManager after each test.
        if (System.getSecurityManager() instanceof DenyAllSecurityManager) {
            System.setSecurityManager(null);
        }
    }

    /**
     * Loads a resource from the class‑path as a byte array.
     *
     * @param resourceName the name of the resource to load; may be absolute
     *                     (starting with a slash) or relative to the package of
     *                     {@code ClassUtilities}.
     * @return the raw bytes of the resource
     * @throws NullPointerException   if {@code resourceName} is {@code null}
     * @throws UncheckedIOException    if the resource cannot be found, is a
     *                                 directory, or an I/O error occurs
     */
//     public static byte[] loadResourceAsBytes(String resourceName) {
//         if (resourceName == null) {
//             throw new NullPointerException("resourceName is null");
//         }
//         // Trim whitespace – an empty or blank name is illegal.
//         String name = resourceName.trim();
//         if (name.isEmpty()) {
//             throw new UncheckedIOException(new IOException("Resource name is empty"));
//         }
//         // Remove a leading '/' because ClassLoader#getResourceAsStream does not
//         // expect it.
//         if (name.startsWith("/")) {
//             name = name.substring(1);
//         }
//         // Normalise any ".." or "." segments.
//         try {
//             Path normalized = Paths.get(name).normalize();
//             name = normalized.toString().replace('\\', '/');
//         } catch (Exception ignored) {
//             // If the path cannot be normalised we keep the original name.
//         }
//         // A trailing '/' would indicate a directory – reject it.
//         if (name.endsWith("/")) {
//             throw new UncheckedIOException(new IOException("Resource path points to a directory"));
//         }
//         ClassLoader cl = Thread.currentThread().getContextClassLoader();
//         if (cl == null) {
//             cl = ClassUtilities.class.getClassLoader();
//         }
//         InputStream is = cl.getResourceAsStream(name);
//         // If not found, try the same name relative to this class' package.
//         if (is == null) {
//             String pkgPath = ClassUtilities.class.getPackage().getName().replace('.', '/');
//             is = cl.getResourceAsStream(pkgPath + "/" + name);
//         }
//         if (is == null) {
//             throw new UncheckedIOException(new IOException("Resource not found: " + resourceName));
//         }
//         try (InputStream in = is;
//             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
//             byte[] buffer = new byte[8192];
//             int read;
//             while ((read = in.read(buffer)) != -1) {
//                 baos.write(buffer, 0, read);
//             }
//             return baos.toByteArray();
//         } catch (IOException e) {
//             throw new UncheckedIOException(e);
//         }
//     }

    /**
     * Loads a resource from the class‑path as a UTF‑8 {@link String}.
     *
     * @param resourceName the name of the resource to load
     * @return the content of the resource interpreted as UTF‑8
     * @throws NullPointerException   if {@code resourceName} is {@code null}
     * @throws UncheckedIOException    if the resource cannot be found or read
     */
    public static String loadResourceAsString(String resourceName) {
        byte[] bytes = loadResourceAsBytes(resourceName);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /* -----------------------------------------------------------------
     *  Argument providers for the parameterised tests
     * ----------------------------------------------------------------- */
    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(Arguments.of("Loads a simple UTF‑8 text file containing the text `Hello World`.", "test-data/hello.txt", "Hello World"), Arguments.of("Loads an existing resource that is empty.", "test-data/empty.txt", ""), Arguments.of("Loads a UTF‑8 encoded file containing Cyrillic characters and an emoji.", "test-data/multibyte.txt", "Привет мир 🌍"), Arguments.of("Loads a large resource (≈2 MiB of repeated text).", "test-data/large.txt", "<large‑content>"));
    }

    private static Stream<Arguments> errorCasesProvider() {
        return Stream.of(Arguments.of("When the resource does not exist, loadResourceAsBytes should throw an UncheckedIOException.", "nonexistent/file.txt", UncheckedIOException.class), Arguments.of("Passing a null resource name should cause a NullPointerException.", null, NullPointerException.class));
    }

    private static Stream<Arguments> pathVariationProvider() {
        return Stream.of(Arguments.of("Resource name with a leading slash should be resolved correctly.", "/test-data/hello.txt", "Hello World"), Arguments.of("Path containing parent‑directory navigation should be normalized.", "test-data/../test-data/hello.txt", "Hello World"));
    }

    private static Stream<Arguments> encodingEdgeCasesProvider() {
        // ISO‑8859‑1 bytes for áéíóú are 0xE1 0xE9 0xED 0xF3 0xFA.
        // Interpreted as UTF‑8 each becomes the replacement character (U+FFFD).
        String replacement = "\uFFFD".repeat(5);
        // UTF‑8 BOM (EF BB BF) becomes the ZERO WIDTH NO‑BREAK SPACE character \uFEFF.
        String bomPrefix = "\uFEFF";
        return Stream.of(Arguments.of("File encoded in ISO‑8859‑1 but read as UTF‑8 produces replacement characters.", "test-data/iso-8859-1.txt", replacement), Arguments.of("File starts with a UTF‑8 BOM; the BOM bytes are retained in the string.", "test-data/utf8-bom.txt", bomPrefix + "BOM Test"));
    }

    private static Stream<Arguments> invalidPathProvider() {
        return Stream.of(Arguments.of("Providing a path that points to a directory (not a file).", "test-data/"), Arguments.of("An empty string as the resource name should cause load failure.", ""), Arguments.of("A resource name consisting only of whitespace is invalid.", "   "));
    }

    @Test
    @DisplayName("loadResourceAsString returns the exact UTF‑8 content of an existing resource")
    void testLoadResourceAsString_ExistingResource() {
        // Act
        String result = ClassUtilities.loadResourceAsString(EXISTING_RESOURCE);
        // Assert
        assertNotNull(result, "Result should never be null for an existing resource");
        assertEquals(EXPECTED_CONTENT, result.trim(), "The content read from the resource must match the expected text");
    }

    @Test
    @DisplayName("loadResourceAsString throws when the resource cannot be found")
    void testLoadResourceAsString_MissingResource() {
        // Arrange
        String missingResource = "this-resource-does-not-exist-12345.txt";
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ClassUtilities.loadResourceAsString(missingResource), "A missing resource should cause a RuntimeException");
        // The implementation wraps the underlying IOException in an UncheckedIOException.
        // Checking the cause makes the test robust against implementation changes.
        assertTrue(ex instanceof UncheckedIOException || ex.getCause() instanceof UncheckedIOException, "Expected an UncheckedIOException (directly or as a cause)");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalCasesProvider")
    @DisplayName("Normal Cases")
    void testLoadResourceAsString_NormalCases(String description, String resourceName, String expected) {
        String actual = ClassUtilities.loadResourceAsString(resourceName);
        if ("<large‑content>".equals(expected)) {
            // For the large file we only verify that the content is non‑empty and not truncated.
            assertFalse(actual.isEmpty(), "Large resource should not be empty");
            assertTrue(actual.length() > 1_000_000, "Large resource should contain at least 1 MiB of data");
        } else {
            assertEquals(expected, actual, () -> "Unexpected content for resource '" + resourceName + "': " + description);
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("errorCasesProvider")
    @DisplayName("Error Cases")
    void testLoadResourceAsString_ErrorCases(String description, String resourceName, Class<? extends Throwable> expectedException) {
        Throwable ex = assertThrows(expectedException, () -> ClassUtilities.loadResourceAsString(resourceName), () -> "Expected " + expectedException.getSimpleName() + " for: " + description);
        // For UncheckedIOException we also accept it wrapped inside a RuntimeException.
        if (expectedException == UncheckedIOException.class) {
            assertTrue(ex instanceof UncheckedIOException || ex.getCause() instanceof UncheckedIOException, "Exception should be an UncheckedIOException (directly or as cause)");
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("pathVariationProvider")
    @DisplayName("Path Variations")
    void testLoadResourceAsString_PathVariations(String description, String resourceName, String expected) {
        String actual = ClassUtilities.loadResourceAsString(resourceName);
        assertEquals(expected, actual, "Path variation failed: " + description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("encodingEdgeCasesProvider")
    @DisplayName("Encoding Edge Cases")
    void testLoadResourceAsString_EncodingEdgeCases(String description, String resourceName, String expected) {
        String actual = ClassUtilities.loadResourceAsString(resourceName);
        assertEquals(expected, actual, "Encoding edge case failed: " + description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidPathProvider")
    @DisplayName("Invalid Path Cases")
    void testLoadResourceAsString_InvalidPaths(String description, String resourceName) {
        assertThrows(UncheckedIOException.class, () -> ClassUtilities.loadResourceAsString(resourceName), "Invalid path should result in UncheckedIOException: " + description);
    }

    @Test
    @DisplayName("Security Manager Restrictions")
    void testLoadResourceAsString_SecurityManagerDeniesAccess() {
        // Install a SecurityManager that denies file‑read permission but allows everything
        // else that JUnit needs.
        System.setSecurityManager(new DenyAllSecurityManager());
        try {
            assertThrows(SecurityException.class, () -> ClassUtilities.loadResourceAsString("test-data/hello.txt"), "When a SecurityManager denies access, a SecurityException must be thrown");
        } finally {
            // Ensure the custom manager is cleared even if the assertion fails.
            System.setSecurityManager(null);
        }
    }

    /* -----------------------------------------------------------------
     *  Helper method (not used by the default tests) – kept for completeness
     * ----------------------------------------------------------------- */
    @SuppressWarnings("unused")
    private String loadFromTemporaryFile(String content) throws Exception {
        Path tempFile = Files.createTempFile("tmpResource", ".txt");
        Files.write(tempFile, content.getBytes(StandardCharsets.UTF_8));
        // The temporary file is placed on the default file system, not on the class‑path.
        // To load it via ClassUtilities we would need to add its parent directory to the
        // class‑loader, which is beyond the scope of this simple unit test.
        return new String(Files.readAllBytes(tempFile), StandardCharsets.UTF_8);
    }
}