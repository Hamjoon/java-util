package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TestUtilTest {

    /* --------------------------------------------------------------------
     *  PUBLIC METHODS OF TestUtil (extracted)
     * --------------------------------------------------------------------
     *
     * 1. public static void assertContainsIgnoreCase(String source, String... contains)
     * 2. public static boolean checkContainsIgnoreCase(String source, String... contains)
     * 3. public static String fetchResource(String name)
     * 4. public static boolean isReleaseMode()
     *
     * -------------------------------------------------------------------- */

    /* --------------------------------------------------------------------
     *  BASIC TESTS
     * -------------------------------------------------------------------- */

    @Test
    public void testAssertContainsIgnoreCase_BasicSuccess() {
        String source = "The quick brown Fox jumps over the lazy dog";
        // mixed case, order correct
        TestUtil.assertContainsIgnoreCase(source, "quick", "FOX", "lazy");
    }

    @Test
    public void testCheckContainsIgnoreCase_BasicTrue() {
        String source = "Hello World, this is a TestUtil class.";
        assertTrue(TestUtil.checkContainsIgnoreCase(source, "hello", "testutil"));
    }

    @Test
    public void testCheckContainsIgnoreCase_BasicFalse() {
        String source = "Alpha Beta Gamma";
        assertFalse(TestUtil.checkContainsIgnoreCase(source, "beta", "delta"));
    }

    @Test
    public void testIsReleaseMode_DefaultFalse() {
        // Ensure the system property is cleared for this test
        System.clearProperty("performRelease");
        assertFalse(TestUtil.isReleaseMode());
    }

    @Test
    public void testIsReleaseMode_TrueWhenPropertySet() {
        System.setProperty("performRelease", "true");
        try {
            assertTrue(TestUtil.isReleaseMode());
        } finally {
            // clean up to avoid side‑effects on other tests
            System.clearProperty("performRelease");
        }
    }

    /* --------------------------------------------------------------------
     *  EDGE CASE & EXCEPTION TESTS
     * -------------------------------------------------------------------- */

    // ---- assertContainsIgnoreCase edge cases ----
    @Test
    public void testAssertContainsIgnoreCase_EmptyContainsArray() {
        // Should pass – nothing to look for
        TestUtil.assertContainsIgnoreCase("any source string");
    }

    @Test
    public void testAssertContainsIgnoreCase_ContainsIsSubsetInOrder() {
        String source = "One Two Three Four Five";
        // Sub‑set that appears in order – should succeed
        TestUtil.assertContainsIgnoreCase(source, "two", "four");
    }

    @Test(expected = AssertionError.class)
    public void testAssertContainsIgnoreCase_MissingTokenThrowsAssertionError() {
        String source = "Alpha Beta Gamma";
        // "delta" does not exist – expect an AssertionError
        TestUtil.assertContainsIgnoreCase(source, "beta", "delta");
    }

    @Test(expected = AssertionError.class)
    public void testAssertContainsIgnoreCase_WrongOrderThrowsAssertionError() {
        String source = "first second third";
        // Tokens are present but reversed order – should fail
        TestUtil.assertContainsIgnoreCase(source, "third", "first");
    }

    // ---- checkContainsIgnoreCase edge cases ----
    @Test
    public void testCheckContainsIgnoreCase_EmptyContainsArray_ReturnsTrue() {
        // No tokens to check → trivially true
        assertTrue(TestUtil.checkContainsIgnoreCase("anything"));
    }

    @Test
    public void testCheckContainsIgnoreCase_TokenAppearsMultipleTimes_StillTrue() {
        String source = "repeat repeat repeat";
        assertTrue(TestUtil.checkContainsIgnoreCase(source, "repeat", "repeat"));
    }

    @Test
    public void testCheckContainsIgnoreCase_TokenCaseInsensitive() {
        String source = "CaSe InSeNsItIvE";
        assertTrue(TestUtil.checkContainsIgnoreCase(source, "case", "insensitive"));
    }

    @Test
    public void testCheckContainsIgnoreCase_OrderMatters_FalseWhenOutOfOrder() {
        String source = "a b c d e";
        assertFalse(TestUtil.checkContainsIgnoreCase(source, "c", "b"));
    }

    // ---- fetchResource edge cases ----
    @Test
    public void testFetchResource_NonExistentResource_ThrowsRuntimeException() {
        String bogusName = "this_resource_does_not_exist_12345.txt";
        try {
            TestUtil.fetchResource(bogusName);
            fail("Expected RuntimeException due to missing resource");
        } catch (RuntimeException e) {
            // Verify that the cause is an IllegalArgumentException or NullPointerException
            // depending on the JDK's handling of getResource returning null.
            assertThat(e.getCause(), anyOf(
                    instanceOf(IllegalArgumentException.class),
                    instanceOf(NullPointerException.class)
            ));
        }
    }

    @Test
    public void testFetchResource_ValidResource_ReturnsExactContent() throws Exception {
        // Create a temporary resource file on the classpath.
        // The test writes a file into the same package directory where TestUtil.class resides.
        // This works because getResource("/") looks at the root of the classpath.
        String fileName = "testUtilResource.txt";
        String fileContent = "Hello from TestUtil resource!";
        // Determine the directory that corresponds to the root of the classpath.
        java.net.URL rootUrl = TestUtil.class.getResource("/");
        java.nio.file.Path rootPath = java.nio.file.Paths.get(rootUrl.toURI());
        java.nio.file.Path tempFile = rootPath.resolve(fileName);
        try {
            java.nio.file.Files.write(tempFile, fileContent.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            // Now fetch via the utility method.
            String fetched = TestUtil.fetchResource(fileName);
            assertEquals(fileContent, fetched);
        } finally {
            // Clean up the temporary file so it does not pollute subsequent test runs.
            java.nio.file.Files.deleteIfExists(tempFile);
        }
    }

    // ---- isReleaseMode edge cases ----
    @Test
    public void testIsReleaseMode_InvalidBooleanStringDefaultsToFalse() {
        System.setProperty("performRelease", "notABoolean");
        try {
            // Boolean.parseBoolean returns false for any string that is not exactly "true" (ignoring case)
            assertFalse(TestUtil.isReleaseMode());
        } finally {
            System.clearProperty("performRelease");
        }
    }
}
