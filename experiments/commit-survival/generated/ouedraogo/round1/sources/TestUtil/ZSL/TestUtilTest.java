package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TestUtilTest {

    /* -------------------------------------------------------------
     * Tests for assertContainsIgnoreCase
     * ------------------------------------------------------------- */

    @Test
    public void testAssertContainsIgnoreCase_SucceedsWhenAllTokensPresentInOrder_IgnoringCase() {
        String source = "The quick Brown fox jumps over the lazy Dog.";
        // tokens are present, mixed case, correct order
        TestUtil.assertContainsIgnoreCase(source, "quick", "BROWN", "fox", "JUMPS", "dog");
        // If no AssertionError is thrown the test passes
    }

    @Test
    public void testAssertContainsIgnoreCase_FailsWhenTokenMissing() {
        String source = "Alpha beta gamma";
        try {
            TestUtil.assertContainsIgnoreCase(source, "beta", "delta");
            fail("Expected an AssertionError because 'delta' is not present");
        } catch (AssertionError e) {
            assertThat(e.getMessage(), containsString("'delta' not found"));
        }
    }

    @Test
    public void testAssertContainsIgnoreCase_FailsWhenTokensOutOfOrder() {
        String source = "One two three four";
        try {
            // "four" appears after "three" in the source, but we ask for "four" then "three"
            TestUtil.assertContainsIgnoreCase(source, "four", "three");
            fail("Expected an AssertionError because tokens are out of order");
        } catch (AssertionError e) {
            // The message should reference the first token that could not be found in the expected order
            assertThat(e.getMessage(), containsString("'four' not found"));
        }
    }

    /* -------------------------------------------------------------
     * Tests for checkContainsIgnoreCase
     * ------------------------------------------------------------- */

    @Test
    public void testCheckContainsIgnoreCase_ReturnsTrueWhenAllTokensPresentInOrder_IgnoringCase() {
        String source = "Spring is a powerful framework for Java developers.";
        boolean result = TestUtil.checkContainsIgnoreCase(source,
                "spring", "POWERFUL", "java");
        assertTrue("All tokens are present in order, should return true", result);
    }

    @Test
    public void testCheckContainsIgnoreCase_ReturnsFalseWhenTokenMissing() {
        String source = "Red green blue";
        boolean result = TestUtil.checkContainsIgnoreCase(source, "green", "yellow");
        assertFalse("Missing token 'yellow' should cause false", result);
    }

    @Test
    public void testCheckContainsIgnoreCase_ReturnsFalseWhenTokensOutOfOrder() {
        String source = "cat dog mouse";
        // "mouse" appears after "dog" but we request "mouse" before "dog"
        boolean result = TestUtil.checkContainsIgnoreCase(source, "mouse", "dog");
        assertFalse("Tokens out of order should cause false", result);
    }

    @Test
    public void testCheckContainsIgnoreCase_EmptyContainsArrayReturnsTrue() {
        String source = "any non‑empty string";
        boolean result = TestUtil.checkContainsIgnoreCase(source);
        assertTrue("Empty var‑args should be considered a successful match", result);
    }

    @Test
    public void testCheckContainsIgnoreCase_SourceEmptyReturnsFalseUnlessNoTokens() {
        String source = "";
        boolean resultWithToken = TestUtil.checkContainsIgnoreCase(source, "anything");
        assertFalse("Non‑empty token cannot be found in empty source", resultWithToken);

        boolean resultNoToken = TestUtil.checkContainsIgnoreCase(source);
        assertTrue("No tokens to check should return true even for empty source", resultNoToken);
    }

    /* -------------------------------------------------------------
     * Tests for fetchResource
     * ------------------------------------------------------------- */

    @Test
    public void testFetchResource_ThrowsRuntimeExceptionWhenResourceNotFound() {
        String nonExistent = "this_resource_does_not_exist_12345.txt";
        try {
            TestUtil.fetchResource(nonExistent);
            fail("Expected RuntimeException because the resource does not exist");
        } catch (RuntimeException e) {
            // Verify that the cause is a NullPointerException or a similar lookup failure
            assertThat(e.getCause(), anyOf(
                    instanceOf(NullPointerException.class),
                    instanceOf(IllegalArgumentException.class),
                    instanceOf(java.io.IOException.class)
            ));
        }
    }

    @Test
    public void testFetchResource_ReturnsContentWhenResourceExists() throws Exception {
        // Create a temporary resource file in the same package as TestUtil.
        // The file will be placed under the target/classes root at runtime.
        String resourceName = "TestUtilTest_temp_resource.txt";
        String expectedContent = "Line1\nLine2\nLine3";

        // Determine the directory where TestUtil.class is loaded from
        java.net.URL classLocation = TestUtil.class.getProtectionDomain()
                .getCodeSource().getLocation();
        java.nio.file.Path baseDir = java.nio.file.Paths.get(classLocation.toURI());

        // Write the temporary resource file
        java.nio.file.Path resourcePath = baseDir.resolve(resourceName);
        java.nio.file.Files.write(resourcePath,
                expectedContent.getBytes(java.nio.charset.StandardCharsets.UTF_8));

        try {
            // Now fetch the resource using the method under test
            String actual = TestUtil.fetchResource(resourceName);
            assertEquals("Content read from resource should match expected", expectedContent, actual);
        } finally {
            // Clean up the temporary file regardless of test outcome
            java.nio.file.Files.deleteIfExists(resourcePath);
        }
    }
}
