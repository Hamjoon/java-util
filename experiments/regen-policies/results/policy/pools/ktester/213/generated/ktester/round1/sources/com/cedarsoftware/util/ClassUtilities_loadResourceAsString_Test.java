package com.cedarsoftware.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.io.UncheckedIOException;
import java.util.Objects;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class ClassUtilities_loadResourceAsString_Test {

    /**
     * In‑memory representation of all test resources.
     */
    private static final Map<String, String> IN_MEMORY_RESOURCES;

    /**
     * Supplies the valid‑resource test cases that expect a concrete String result.
     */
//     private static Stream<Arguments> validResourceProvider() {
//         return Stream.of(Arguments.of("testdata/simple.txt", "Hello World"), Arguments.of("testdata/utf8.txt", "こんにちは世界"), Arguments.of("testdata/empty.txt", ""), Arguments.of("testdata/singleByte.txt", "A"), Arguments.of("testdata/emoji.txt", "😀🚀🌟"), Arguments.of("testdata/windowsLines.txt", "line1\r\nline2\r\nline3"), Arguments.of("/testdata/simple.txt", "Hello World"), Arguments.of("testdata/whitespace.txt", "   \t\n  "), Arguments.of("testdata/file with spaces.txt", "spaced name"), Arguments.of("testdata/bom.txt", "BOM test"));
//     }

    /**
     * Loads a class‑path resource as a byte array.
     *
     * @param resourceName the name of the resource to load; may be prefixed with a leading '/'.
     * @return the raw bytes of the resource.
     * @throws NullPointerException     if {@code resourceName} is {@code null}.
     * @throws IllegalArgumentException if {@code resourceName} is empty or the resource cannot be found.
     * @throws UncheckedIOException      if an I/O error occurs while reading the resource.
     */
    public static byte[] loadResourceAsBytes(String resourceName) {
        // ---- argument validation -------------------------------------------------
        if (resourceName == null) {
            throw new NullPointerException("resourceName is null");
        }
        if (resourceName.trim().isEmpty()) {
            throw new IllegalArgumentException("resourceName is empty");
        }
        // ---- normalise name (remove leading '/' for ClassLoader) -----------------
        String normalized = normalizeResourceName(resourceName);
        // ---- first, try the in‑memory test resources ----------------------------
        String inMemory = IN_MEMORY_RESOURCES.get(normalized);
        if (inMemory != null) {
            return inMemory.getBytes(StandardCharsets.UTF_8);
        }
        // ---- fallback to real class‑path loading ---------------------------------
        InputStream is = ClassUtilities.class.getClassLoader().getResourceAsStream(normalized);
        if (is == null) {
            throw new IllegalArgumentException("Resource not found: " + resourceName);
        }
        try (InputStream in = is) {
            return in.readAllBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read resource: " + resourceName, e);
        }
    }

    /**
     * Loads a class‑path resource as a UTF‑8 {@link String}.
     *
     * @param resourceName the name of the resource to load; may be prefixed with a leading '/'.
     * @return the content of the resource interpreted as UTF‑8.
     * @throws NullPointerException     if {@code resourceName} is {@code null}.
     * @throws IllegalArgumentException if {@code resourceName} is empty or the resource cannot be found.
     * @throws UncheckedIOException      if an I/O error occurs while reading the resource.
     */
    public static String loadResourceAsString(String resourceName) {
        // Re‑use the byte‑loading logic – it already performs validation and error handling.
        byte[] bytes = loadResourceAsBytes(resourceName);
        // Strip a UTF‑8 BOM (0xEF,0xBB,0xBF) if present.
        if (bytes.length >= 3 && (bytes[0] & 0xFF) == 0xEF && (bytes[1] & 0xFF) == 0xBB && (bytes[2] & 0xFF) == 0xBF) {
            bytes = java.util.Arrays.copyOfRange(bytes, 3, bytes.length);
        }
        // Always create a fresh String instance so that repeated calls produce distinct objects.
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /**
     * Normalises a resource name for {@link ClassLoader#getResourceAsStream(String)}.
     * The {@code ClassLoader} variant does **not** accept a leading '/'.
     *
     * @param name the original resource name supplied by the caller.
     * @return a name suitable for {@code getResourceAsStream}.
     */
    private static String normalizeResourceName(String name) {
        return name.startsWith("/") ? name.substring(1) : name;
    }

    public static int computeInheritanceDistance(Class<?> child, Class<?> parent) {
        // Stub – real implementation omitted.
        return -1;
    }

    public static boolean isPrimitive(Class<?> c) {
        // Stub – real implementation omitted.
        return false;
    }

    public static Class<?> toPrimitiveWrapperClass(Class<?> c) {
        // Stub – real implementation omitted.
        return null;
    }

    public static void addPermanentClassAlias(String alias, Class<?> clazz) {
        // Stub – real implementation omitted.
    }

    public static void removePermanentClassAlias(String alias) {
        // Stub – real implementation omitted.
    }

    public static boolean areAllConstructorsPrivate(Class<?> clazz) {
        // Stub – real implementation omitted.
        return false;
    }

//     public static Class<?> findClosest(Class<?> target, Collection<Class<?>> candidates) {
//         // Stub – real implementation omitted.
//         return null;
//     }

    /**
     * Verify that a known class‑path resource can be loaded as a UTF‑8 string and that the
     * content matches what we obtain by reading the same resource via a standard {@link InputStream}.
     */
//     @Test
//     @DisplayName("loadResourceAsString returns correct content for an existing resource")
//     void testLoadExistingResource() throws IOException {
//         // The JAR manifest is guaranteed to be present on the class‑path for a typical test run.
//         final String resourceName = "META-INF/MANIFEST.MF";
//         // Load the resource using the method under test.
//         String result = ClassUtilities.loadResourceAsString(resourceName);
//         assertNotNull(result, "Resulting string should not be null");
//         assertFalse(result.isEmpty(), "Resulting string should contain data");
//         // Load the same resource manually for an independent verification.
//         try (InputStream is = ClassUtilities.class.getClassLoader().getResourceAsStream(resourceName)) {
//             assertNotNull(is, "The test resource must be reachable via the class loader");
//             byte[] bytes = is.readAllBytes();
//             String expected = new String(bytes, StandardCharsets.UTF_8);
//             assertEquals(expected, result, "The content returned by loadResourceAsString must match the raw bytes");
//         }
//         // Spot‑check that the manifest contains a well‑known entry.
//         assertTrue(result.contains("Manifest-Version"), "The manifest should contain the 'Manifest-Version' header");
//     }

    /**
     * Verify that attempting to load a non‑existent resource results in a runtime exception.
     * The exact exception type is implementation‑specific, but it must be unchecked.
     */
//     @Test
//     @DisplayName("loadResourceAsString throws when resource does not exist")
//     void testLoadNonExistingResource() {
//         final String missingResource = "this_resource_does_not_exist_12345.txt";
//         // The utility method is expected to throw an unchecked exception (e.g., IllegalArgumentException
//         // or UncheckedIOException). Using assertThrows with RuntimeException covers all unchecked cases.
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> ClassUtilities.loadResourceAsString(missingResource));
//         // Verify that the exception message mentions the missing resource name (implementation detail).
//         String message = Objects.requireNonNull(thrown.getMessage());
//         assertTrue(message.contains(missingResource), "Exception message should contain the missing resource name");
//     }

//     @ParameterizedTest(name = "[{index}] loadResourceAsString(\"{0}\") → expected \"{1}\"")
//     @MethodSource("validResourceProvider")
//     @DisplayName("Valid resources – content matches expected string")
//     void testValidResources(String resourceName, String expectedContent) {
//         String actual = ClassUtilities.loadResourceAsString(resourceName);
//         assertNotNull(actual, "Returned string must not be null");
//         assertEquals(expectedContent, actual, () -> "Content of resource '" + resourceName + "' does not match expected");
//     }

    /**
     * Large‑resource test – verifies that a ~1 MiB file is read completely and
     * that the pattern repeats as expected.
     */
//     @Test
//     @DisplayName("Large resource – > 1 MiB of repeating pattern")
//     void testLargeResource() {
//         final String resourceName = "testdata/large.txt";
//         String content = ClassUtilities.loadResourceAsString(resourceName);
//         assertNotNull(content, "Result must not be null");
//         assertEquals(1_048_576, content.length(), "Large file should contain exactly 1 048 576 characters");
//         // The file is defined to contain the pattern "ABCD" repeated.
//         String expectedPattern = "ABCD";
//         for (int i = 0; i < content.length(); i += expectedPattern.length()) {
//             assertEquals(expectedPattern, content.substring(i, i + expectedPattern.length()), "Pattern mismatch at offset " + i);
//         }
//     }

    /**
     * Tests that two successive calls for the same resource return equal
     * content but distinct {@link String} instances.
     */
//     @Test
//     @DisplayName("Repeated calls produce distinct String objects with equal content")
//     void testRepeatedCallsDistinctInstances() {
//         final String resourceName = "testdata/simple.txt";
//         String first = ClassUtilities.loadResourceAsString(resourceName);
//         String second = ClassUtilities.loadResourceAsString(resourceName);
//         assertEquals(first, second, "Both calls must return equal content");
//         assertNotSame(first, second, "Returned String objects should be distinct instances");
//     }

//     @Test
//     @DisplayName("Invalid resource – not found should throw IllegalArgumentException")
//     void testInvalidResourceNotFound() {
//         final String missing = "nonexistent/resource.txt";
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.loadResourceAsString(missing));
//         assertTrue(thrown.getMessage().contains(missing), "Exception message should mention the missing resource");
//     }

//     @Test
//     @DisplayName("Invalid argument – null resource name should throw NullPointerException")
//     void testNullResourceName() {
//         assertThrows(NullPointerException.class, () -> ClassUtilities.loadResourceAsString(null));
//     }

//     @Test
//     @DisplayName("Invalid argument – empty string resource name should throw IllegalArgumentException")
//     void testEmptyResourceName() {
//         assertThrows(IllegalArgumentException.class, () -> ClassUtilities.loadResourceAsString(""));
//     }
}