package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TestUtil_fetchResource_Test {

    private static final String SAMPLE_NAME = "sample.txt";

    private static final String SAMPLE_CONTENT = "Hello, TestUtil!";

    private static final String EMPTY_NAME = "empty.txt";

    private static final String EMPTY_CONTENT = "";

    private static Stream<Arguments> provideSuccessCases() {
        return Stream.of(// regular file with text
        Arguments.of(SAMPLE_NAME, SAMPLE_CONTENT), // empty file
        Arguments.of(EMPTY_NAME, EMPTY_CONTENT));
    }

    @Test
    @DisplayName("fetchResource returns the content of an existing class‑path resource")
    void testFetchResourceSuccess() {
        // given – the name of a resource that exists on the test class‑path
        // (see class‑level Javadoc for placement instructions)
        // when
        String result = TestUtil.fetchResource(SAMPLE_NAME);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(SAMPLE_CONTENT, result, "Content of the resource does not match expected");
    }

    @Test
    @DisplayName("fetchResource throws RuntimeException when the resource cannot be found")
    void testFetchResourceNotFound() {
        // given – a name that is guaranteed not to exist
        String missingName = "non‑existent‑resource-12345.txt";
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> TestUtil.fetchResource(missingName), "Expected fetchResource to throw RuntimeException for missing resource");
        // The cause should be a NullPointerException because getResource returned null
        assertTrue(thrown.getCause() instanceof NullPointerException, "Root cause should be NullPointerException when resource is missing");
    }

    /* --------------------------------------------------------------------- *
     *  Null name – should be wrapped in RuntimeException
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("fetchResource throws RuntimeException when name is null")
    void testFetchResourceNullName() {
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> TestUtil.fetchResource(null), "Expected RuntimeException for null resource name");
        // The root cause is a NullPointerException caused by url being null
        assertTrue(thrown.getCause() instanceof NullPointerException, "Root cause should be NullPointerException");
    }

    /* --------------------------------------------------------------------- *
     *  Non‑existent resource – also wrapped in RuntimeException
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("fetchResource throws RuntimeException when resource does not exist")
    void testFetchResourceNonExistent() {
        String missingName = "doesNotExist.txt";
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> TestUtil.fetchResource(missingName), "Expected RuntimeException for missing resource");
        // getResource returns null → NullPointerException when .toURI() is called
        assertTrue(thrown.getCause() instanceof NullPointerException, "Root cause should be NullPointerException");
    }

    /* --------------------------------------------------------------------- *
     *  Name already starts with a leading slash – results in double slash
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("fetchResource throws RuntimeException for name with leading slash")
    void testFetchResourceNameWithLeadingSlash() {
        String nameWithSlash = "/sample.txt";
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> TestUtil.fetchResource(nameWithSlash), "Expected RuntimeException for name beginning with '/'");
        // The double slash makes getResource return null → NullPointerException
        assertTrue(thrown.getCause() instanceof NullPointerException, "Root cause should be NullPointerException");
    }

    /* --------------------------------------------------------------------- *
     *  Resource points to a directory – Files.readAllBytes throws IOException
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("fetchResource throws RuntimeException when the name points to a directory")
    void testFetchResourceDirectory() {
        // a folder placed under src/test/resources
        String dirName = "resourceFolder";
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> TestUtil.fetchResource(dirName), "Expected RuntimeException when resource is a directory");
        // Underlying cause should be an IOException (or similar) wrapped in RuntimeException
        assertNotNull(thrown.getCause(), "Root cause should not be null");
    }

    /* --------------------------------------------------------------------- *
     *  Path traversal attempt – should not resolve and thus fail
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("fetchResource throws RuntimeException for path‑traversal name")
    void testFetchResourcePathTraversal() {
        String traversalName = "../outside.txt";
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> TestUtil.fetchResource(traversalName), "Expected RuntimeException for path‑traversal name");
        // Most likely a NullPointerException because getResource returns null
        assertTrue(thrown.getCause() instanceof NullPointerException, "Root cause should be NullPointerException");
    }

    /* --------------------------------------------------------------------- *
     *  Empty string as name – leads to getResource('/') which may be a directory
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("fetchResource throws RuntimeException for empty name")
    void testFetchResourceEmptyName() {
        String emptyName = "";
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> TestUtil.fetchResource(emptyName), "Expected RuntimeException for empty resource name");
        // The exact cause can vary (NullPointerException or IllegalArgumentException)
        assertNotNull(thrown.getCause(), "Root cause should not be null");
    }
}
