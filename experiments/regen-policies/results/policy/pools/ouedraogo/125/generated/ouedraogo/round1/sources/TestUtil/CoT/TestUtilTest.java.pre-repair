package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TestUtilTest {

    /** --------------------------------------------------------------------
     *  List of public methods in TestUtil (for reference)
     *  --------------------------------------------------------------------
     *  1. public static void assertContainsIgnoreCase(String source, String... contains)
     *  2. public static boolean checkContainsIgnoreCase(String source, String... contains)
     *  3. public static String fetchResource(String name)
     *  4. public static boolean isReleaseMode()
     *  --------------------------------------------------------------------
     */

    private static final String ORIGINAL_PERFORM_RELEASE = System.getProperty("performRelease");

    @Before
    public void setUp() {
        // Ensure the system property is cleared before each test
        System.clearProperty("performRelease");
    }

    @After
    public void tearDown() {
        // Restore original system property value after tests
        if (ORIGINAL_PERFORM_RELEASE != null) {
            System.setProperty("performRelease", ORIGINAL_PERFORM_RELEASE);
        } else {
            System.clearProperty("performRelease");
        }
    }

    // ------------------------------------------------------------------------
    // Basic tests for assertContainsIgnoreCase
    // ------------------------------------------------------------------------
    @Test
    public void testAssertContainsIgnoreCase_SimpleMatch() {
        String source = "The quick brown fox jumps over the lazy dog";
        TestUtil.assertContainsIgnoreCase(source, "quick", "FOX", "lazy");
    }

    @Test
    public void testAssertContainsIgnoreCase_EmptyContainsArray() {
        // No strings to check – should pass without any assertion error
        TestUtil.assertContainsIgnoreCase("any text");
    }

    @Test(expected = AssertionError.class)
    public void testAssertContainsIgnoreCase_MissingToken() {
        String source = "Hello World";
        // "planet" does not exist in source – should trigger an AssertionError
        TestUtil.assertContainsIgnoreCase(source, "hello", "planet");
    }

    @Test(expected = AssertionError.class)
    public void testAssertContainsIgnoreCase_WrongOrder() {
        String source = "abc def ghi";
        // Tokens are present but in wrong order – the method asserts order
        TestUtil.assertContainsIgnoreCase(source, "ghi", "abc");
    }

    @Test(expected = NullPointerException.class)
    public void testAssertContainsIgnoreCase_NullSource() {
        TestUtil.assertContainsIgnoreCase(null, "anything");
    }

    // ------------------------------------------------------------------------
    // Basic tests for checkContainsIgnoreCase
    // ------------------------------------------------------------------------
    @Test
    public void testCheckContainsIgnoreCase_AllPresentInOrder() {
        String source = "Java unit testing with JUnit";
        assertTrue(TestUtil.checkContainsIgnoreCase(source, "java", "UNIT", "junit"));
    }

    @Test
    public void testCheckContainsIgnoreCase_MissingTokenReturnsFalse() {
        String source = "sample text";
        assertFalse(TestUtil.checkContainsIgnoreCase(source, "sample", "missing"));
    }

    @Test
    public void testCheckContainsIgnoreCase_WrongOrderReturnsFalse() {
        String source = "first second third";
        // tokens exist but order is reversed
        assertFalse(TestUtil.checkContainsIgnoreCase(source, "third", "first"));
    }

    @Test
    public void testCheckContainsIgnoreCase_EmptyContainsArrayReturnsTrue() {
        // No tokens to verify – contract is to return true
        assertTrue(TestUtil.checkContainsIgnoreCase("anything"));
    }

    @Test(expected = NullPointerException.class)
    public void testCheckContainsIgnoreCase_NullSource() {
        TestUtil.checkContainsIgnoreCase(null, "anything");
    }

    // ------------------------------------------------------------------------
    // Tests for fetchResource
    // ------------------------------------------------------------------------
    @Test(expected = RuntimeException.class)
    public void testFetchResource_NonExistentResourceThrowsRuntimeException() {
        // This resource does not exist on the classpath; method should wrap the NPE/IOE in RuntimeException
        TestUtil.fetchResource("nonexistent_resource_12345.txt");
    }

    @Test
    public void testFetchResource_ValidResourceReturnsContent() throws Exception {
        // Create a temporary resource file on the classpath root.
        // The test writes a file to the same directory where compiled classes are located.
        // This works because TestUtil uses getResource("/") which resolves to the root of the classpath.
        String fileName = "temp_test_resource.txt";
        String fileContent = "Hello TestUtil Resource";

        // Determine the directory that corresponds to the root of the classpath for this test class.
        java.net.URL rootUrl = TestUtil.class.getResource("/");
        assertNotNull("Classpath root URL should not be null", rootUrl);
        java.nio.file.Path rootPath = java.nio.file.Paths.get(rootUrl.toURI());

        java.nio.file.Path tempFile = rootPath.resolve(fileName);
        try {
            java.nio.file.Files.write(tempFile, fileContent.getBytes(java.nio.charset.StandardCharsets.UTF_8));

            // Now fetch the resource via the utility method.
            String result = TestUtil.fetchResource(fileName);
            assertEquals(fileContent, result);
        } finally {
            // Clean up the temporary file regardless of test outcome.
            java.nio.file.Files.deleteIfExists(tempFile);
        }
    }

    // ------------------------------------------------------------------------
    // Tests for isReleaseMode
    // ------------------------------------------------------------------------
    @Test
    public void testIsReleaseMode_DefaultIsFalse() {
        // No system property set – should be false
        assertFalse(TestUtil.isReleaseMode());
    }

    @Test
    public void testIsReleaseMode_PropertyTrue() {
        System.setProperty("performRelease", "true");
        assertTrue(TestUtil.isReleaseMode());
    }

    @Test
    public void testIsReleaseMode_PropertyInvalidValueTreatedAsFalse() {
        System.setProperty("performRelease", "notABoolean");
        // Boolean.parseBoolean returns false for any value other than "true" (ignoring case)
        assertFalse(TestUtil.isReleaseMode());
    }

    @Test
    public void testIsReleaseMode_PropertyCaseInsensitive() {
        System.setProperty("performRelease", "TrUe");
        assertTrue(TestUtil.isReleaseMode());
    }
}
