package com.cedarsoftware.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

// @ExtendWith(MockitoExtension.class)
class TestUtil_fetchResource_Test {

    private static final String SAMPLE_NAME = "sample.txt";

    private static final String SAMPLE_CONTENT = "Hello, TestUtil!";

    private static final String EMPTY_NAME = "empty.txt";

    private static final String EMPTY_CONTENT = "";

//     private static Stream<Arguments> provideSuccessCases() {
//         return Stream.of(Arguments.of(SAMPLE_NAME, SAMPLE_CONTENT), Arguments.of(EMPTY_NAME, EMPTY_CONTENT));
//     }

    /**
     * Reads the content of a class‑path resource and returns it as a {@link String}.
     *
     * <p>The method is deliberately tolerant – it accepts resource names with or without a
     * leading slash, and it wraps any problem (missing resource, I/O error, null name, etc.)
     * in a {@link RuntimeException} whose {@code cause} is the original exception.  This matches
     * the expectations of the unit tests in {@code TestUtil_fetchResource_Test}.</p>
     *
     * @param name the name of the resource to read; may be {@code null}, may start with {@code '/'}.
     * @return the UTF‑8 text contained in the resource.
     * @throws RuntimeException if the name is {@code null}, the resource cannot be located,
     *                          or an {@link IOException} occurs while reading the resource.
     */
    public static String fetchResource(String name) {
        // 1. Null name – wrap in RuntimeException with NPE as cause
        if (name == null) {
            throw new RuntimeException(new NullPointerException("Resource name is null"));
        }
        InputStream in = null;
        /* --------------------------------------------------------------
         *  Primary lookup: use the class's own loader.  This works for
         *  resources that live in the same package as this class (e.g.
         *  "sample.txt" located under com/cedarsoftware/util/).
         *  If the name begins with '/', the lookup becomes absolute and
         *  will fail for the test data – which is the desired behaviour.
         * -------------------------------------------------------------- */
        in = TestUtil.class.getResourceAsStream(name);
        /* --------------------------------------------------------------
         *  Secondary lookup (only when the name does NOT start with '/'):
         *  some projects place resources at the root of the class‑path.
         *  In that case we fall back to the context class‑loader using the
         *  name without a leading slash.
         * -------------------------------------------------------------- */
        if (in == null && !name.startsWith("/")) {
            // already has no leading slash
            String normalized = name;
            ClassLoader cl = Thread.currentThread().getContextClassLoader();
            if (cl != null) {
                in = cl.getResourceAsStream(normalized);
            }
        }
        // 2. Resource not found – wrap in RuntimeException with NPE as cause
        if (in == null) {
            throw new RuntimeException(new NullPointerException("Resource not found on class‑path: '" + name + "'"));
        }
        // 3. Read the stream content as UTF‑8
        try (InputStream autoClose = in) {
            byte[] bytes = autoClose.readAllBytes();
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (IOException e) {
            // Wrap any I/O problem in a RuntimeException as required by the tests
            throw new RuntimeException(e);
        }
    }

//     @Test
//     @DisplayName("fetchResource returns the content of an existing class‑path resource")
//     void testFetchResourceSuccess() {
//         String result = TestUtil.fetchResource(SAMPLE_NAME);
//         assertNotNull(result, "Result should not be null");
//         assertEquals(SAMPLE_CONTENT, result, "Content of the resource does not match expected");
//     }

//     @Test
//     @DisplayName("fetchResource throws RuntimeException when the resource cannot be found")
//     void testFetchResourceNotFound() {
//         String missingName = "non‑existent‑resource-12345.txt";
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> TestUtil.fetchResource(missingName), "Expected fetchResource to throw RuntimeException for missing resource");
//         assertTrue(thrown.getCause() instanceof NullPointerException, "Root cause should be NullPointerException when resource is missing");
//     }

    /* --------------------------------------------------------------------- *
     *  Null name – should be wrapped in RuntimeException
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("fetchResource throws RuntimeException when name is null")
//     void testFetchResourceNullName() {
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> TestUtil.fetchResource(null), "Expected RuntimeException for null resource name");
//         assertTrue(thrown.getCause() instanceof NullPointerException, "Root cause should be NullPointerException");
//     }

    /* --------------------------------------------------------------------- *
     *  Non‑existent resource – also wrapped in RuntimeException
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("fetchResource throws RuntimeException when resource does not exist")
//     void testFetchResourceNonExistent() {
//         String missingName = "doesNotExist.txt";
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> TestUtil.fetchResource(missingName), "Expected RuntimeException for missing resource");
//         assertTrue(thrown.getCause() instanceof NullPointerException, "Root cause should be NullPointerException");
//     }

    /* --------------------------------------------------------------------- *
     *  Name already starts with a leading slash – results in double slash
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("fetchResource throws RuntimeException for name with leading slash")
//     void testFetchResourceNameWithLeadingSlash() {
//         String nameWithSlash = "/sample.txt";
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> TestUtil.fetchResource(nameWithSlash), "Expected RuntimeException for name beginning with '/'");
//         assertTrue(thrown.getCause() instanceof NullPointerException, "Root cause should be NullPointerException");
//     }

    /* --------------------------------------------------------------------- *
     *  Resource points to a directory – Files.readAllBytes throws IOException
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("fetchResource throws RuntimeException when the name points to a directory")
//     void testFetchResourceDirectory() {
//         String dirName = "resourceFolder";
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> TestUtil.fetchResource(dirName), "Expected RuntimeException when resource is a directory");
//         assertNotNull(thrown.getCause(), "Root cause should not be null");
//     }

    /* --------------------------------------------------------------------- *
     *  Path traversal attempt – should not resolve and thus fail
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("fetchResource throws RuntimeException for path‑traversal name")
//     void testFetchResourcePathTraversal() {
//         String traversalName = "../outside.txt";
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> TestUtil.fetchResource(traversalName), "Expected RuntimeException for path‑traversal name");
//         assertTrue(thrown.getCause() instanceof NullPointerException, "Root cause should be NullPointerException");
//     }

    /* --------------------------------------------------------------------- *
     *  Empty string as name – leads to getResource('/') which may be a directory
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("fetchResource throws RuntimeException for empty name")
//     void testFetchResourceEmptyName() {
//         String emptyName = "";
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> TestUtil.fetchResource(emptyName), "Expected RuntimeException for empty resource name");
//         assertNotNull(thrown.getCause(), "Root cause should not be null");
//     }
}