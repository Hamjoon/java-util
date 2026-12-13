package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_loadResourceAsString_Test {

    /**
     * Supplies the valid‑resource test cases that expect a concrete String result.
     */
    private static Stream<Arguments> validResourceProvider() {
        return Stream.of(// Simple ASCII
        Arguments.of("testdata/simple.txt", "Hello World"), // UTF‑8 multibyte (Japanese)
        Arguments.of("testdata/utf8.txt", "こんにちは世界"), // Empty file
        Arguments.of("testdata/empty.txt", ""), // Single byte file
        Arguments.of("testdata/singleByte.txt", "A"), // Emoji (4‑byte UTF‑8)
        Arguments.of("testdata/emoji.txt", "😀🚀🌟"), // Windows CRLF line endings
        Arguments.of("testdata/windowsLines.txt", "line1\r\nline2\r\nline3"), // Leading slash – the utility should treat it as a class‑path resource
        Arguments.of("/testdata/simple.txt", "Hello World"), // Whitespace‑only content
        Arguments.of("testdata/whitespace.txt", "   \t\n  "), // Name with spaces
        Arguments.of("testdata/file with spaces.txt", "spaced name"), // UTF‑8 BOM handling (BOM must be stripped)
        Arguments.of("testdata/bom.txt", "BOM test"));
    }

    /**
     * Verify that a known class‑path resource can be loaded as a UTF‑8 string and that the
     * content matches what we obtain by reading the same resource via a standard {@link InputStream}.
     */
    @Test
    @DisplayName("loadResourceAsString returns correct content for an existing resource")
    void testLoadExistingResource() throws IOException {
        // The JAR manifest is guaranteed to be present on the class‑path for a typical test run.
        final String resourceName = "META-INF/MANIFEST.MF";
        // Load the resource using the method under test.
        String result = ClassUtilities.loadResourceAsString(resourceName);
        assertNotNull(result, "Resulting string should not be null");
        assertFalse(result.isEmpty(), "Resulting string should contain data");
        // Load the same resource manually for an independent verification.
        try (InputStream is = ClassUtilities.class.getClassLoader().getResourceAsStream(resourceName)) {
            assertNotNull(is, "The test resource must be reachable via the class loader");
            byte[] bytes = is.readAllBytes();
            String expected = new String(bytes, StandardCharsets.UTF_8);
            assertEquals(expected, result, "The content returned by loadResourceAsString must match the raw bytes");
        }
        // Spot‑check that the manifest contains a well‑known entry.
        assertTrue(result.contains("Manifest-Version"), "The manifest should contain the 'Manifest-Version' header");
    }

    /**
     * Verify that attempting to load a non‑existent resource results in a runtime exception.
     * The exact exception type is implementation‑specific, but it must be unchecked.
     */
    @Test
    @DisplayName("loadResourceAsString throws when resource does not exist")
    void testLoadNonExistingResource() {
        final String missingResource = "this_resource_does_not_exist_12345.txt";
        // The utility method is expected to throw an unchecked exception (e.g., IllegalArgumentException
        // or UncheckedIOException). Using assertThrows with RuntimeException covers all unchecked cases.
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> ClassUtilities.loadResourceAsString(missingResource));
        // Verify that the exception message mentions the missing resource name (implementation detail).
        String message = Objects.requireNonNull(thrown.getMessage());
        assertTrue(message.contains(missingResource), "Exception message should contain the missing resource name");
    }

    @ParameterizedTest(name = "[{index}] loadResourceAsString(\"{0}\") → expected \"{1}\"")
    @MethodSource("validResourceProvider")
    @DisplayName("Valid resources – content matches expected string")
    void testValidResources(String resourceName, String expectedContent) {
        String actual = ClassUtilities.loadResourceAsString(resourceName);
        assertNotNull(actual, "Returned string must not be null");
        assertEquals(expectedContent, actual, () -> "Content of resource '" + resourceName + "' does not match expected");
    }

    /**
     * Large‑resource test – verifies that a ~1 MiB file is read completely and
     * that the pattern repeats as expected.
     */
    @Test
    @DisplayName("Large resource – > 1 MiB of repeating pattern")
    void testLargeResource() {
        final String resourceName = "testdata/large.txt";
        String content = ClassUtilities.loadResourceAsString(resourceName);
        assertNotNull(content, "Result must not be null");
        assertEquals(1_048_576, content.length(), "Large file should contain exactly 1 048 576 characters");
        // The file is defined to contain the pattern "ABCD" repeated.
        String expectedPattern = "ABCD";
        for (int i = 0; i < content.length(); i += expectedPattern.length()) {
            assertEquals(expectedPattern, content.substring(i, i + expectedPattern.length()), "Pattern mismatch at offset " + i);
        }
    }

    /**
     * Tests that two successive calls for the same resource return equal
     * content but distinct {@link String} instances.
     */
    @Test
    @DisplayName("Repeated calls produce distinct String objects with equal content")
    void testRepeatedCallsDistinctInstances() {
        final String resourceName = "testdata/simple.txt";
        String first = ClassUtilities.loadResourceAsString(resourceName);
        String second = ClassUtilities.loadResourceAsString(resourceName);
        assertEquals(first, second, "Both calls must return equal content");
        assertNotSame(first, second, "Returned String objects should be distinct instances");
    }

    @Test
    @DisplayName("Invalid resource – not found should throw IllegalArgumentException")
    void testInvalidResourceNotFound() {
        final String missing = "nonexistent/resource.txt";
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.loadResourceAsString(missing));
        assertTrue(thrown.getMessage().contains(missing), "Exception message should mention the missing resource");
    }

    @Test
    @DisplayName("Invalid argument – null resource name should throw NullPointerException")
    void testNullResourceName() {
        assertThrows(NullPointerException.class, () -> ClassUtilities.loadResourceAsString(null));
    }

    @Test
    @DisplayName("Invalid argument – empty string resource name should throw IllegalArgumentException")
    void testEmptyResourceName() {
        assertThrows(IllegalArgumentException.class, () -> ClassUtilities.loadResourceAsString(""));
    }
}
