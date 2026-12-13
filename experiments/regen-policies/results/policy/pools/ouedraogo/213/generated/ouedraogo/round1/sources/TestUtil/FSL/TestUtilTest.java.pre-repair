package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TestUtilTest {

    /* ----------------------------------------------------------------------
     * Tests for assertContainsIgnoreCase
     * ---------------------------------------------------------------------- */

    @Test
    public void assertContainsIgnoreCase_PassesWhenAllTokensPresentInOrder_IrrespectiveOfCase() {
        String source = "The quick BROWN fox jumps over the lazy DOG.";
        // tokens in different cases, but in the correct order
        TestUtil.assertContainsIgnoreCase(source,
                "quick", "brown", "FOX", "jumps", "OVER", "lazy", "dog");
    }

    @Test
    public void assertContainsIgnoreCase_FailsWhenTokenMissing() {
        String source = "Hello world, this is a test.";
        try {
            TestUtil.assertContainsIgnoreCase(source, "hello", "missingToken");
            fail("Expected an AssertionError because a token is missing");
        } catch (AssertionError e) {
            assertThat(e.getMessage(), containsString("'missingToken' not found"));
        }
    }

    @Test
    public void assertContainsIgnoreCase_FailsWhenTokensOutOfOrder() {
        String source = "alpha beta gamma delta";
        try {
            // "delta" appears after "gamma", but we ask for "delta" before "gamma"
            TestUtil.assertContainsIgnoreCase(source, "alpha", "delta", "gamma");
            fail("Expected an AssertionError because tokens are out of order");
        } catch (AssertionError e) {
            // The message will mention the token that could not be found from the current substring
            assertThat(e.getMessage(), containsString("'delta' not found"));
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for checkContainsIgnoreCase
     * ---------------------------------------------------------------------- */

    @Test
    public void checkContainsIgnoreCase_ReturnsTrueWhenAllTokensPresentInOrder() {
        String source = "One Two Three Four Five";
        boolean result = TestUtil.checkContainsIgnoreCase(source,
                "one", "THREE", "five");
        assertTrue(result);
    }

    @Test
    public void checkContainsIgnoreCase_ReturnsFalseWhenATokenIsMissing() {
        String source = "Java JUnit Hamcrest";
        boolean result = TestUtil.checkContainsIgnoreCase(source,
                "java", "mockito"); // "mockito" does not exist
        assertFalse(result);
    }

    @Test
    public void checkContainsIgnoreCase_ReturnsFalseWhenTokensOutOfOrder() {
        String source = "first second third fourth";
        // token "fourth" appears after "third", but we request "fourth" before "second"
        boolean result = TestUtil.checkContainsIgnoreCase(source,
                "first", "fourth", "second");
        assertFalse(result);
    }

    /* ----------------------------------------------------------------------
     * Tests for fetchResource
     * ---------------------------------------------------------------------- */

    @Test
    public void fetchResource_ReturnsFileContentWhenResourceExists() {
        // The JAR/Classpath always contains META-INF/MANIFEST.MF; we use it as a known text resource.
        String content = TestUtil.fetchResource("META-INF/MANIFEST.MF");
        assertNotNull(content);
        // The manifest file always contains the attribute "Manifest-Version"
        assertThat(content, containsString("Manifest-Version"));
    }

    @Test
    public void fetchResource_ThrowsRuntimeExceptionWhenResourceNotFound() {
        try {
            TestUtil.fetchResource("nonexistent_resource_12345.txt");
            fail("Expected RuntimeException because the resource does not exist");
        } catch (RuntimeException e) {
            // The cause should be a NullPointerException or a URISyntaxException wrapped inside.
            assertThat(e.getCause(), instanceOf(Exception.class));
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for isReleaseMode
     * ---------------------------------------------------------------------- */

    @Test
    public void isReleaseMode_ReturnsTrueWhenSystemPropertySetToTrue() {
        String original = System.getProperty("performRelease");
        try {
            System.setProperty("performRelease", "true");
            assertTrue(TestUtil.isReleaseMode());
        } finally {
            // restore original value to avoid side‑effects on other tests
            if (original != null) {
                System.setProperty("performRelease", original);
            } else {
                System.clearProperty("performRelease");
            }
        }
    }

    @Test
    public void isReleaseMode_ReturnsFalseWhenSystemPropertyNotSetOrFalse() {
        String original = System.getProperty("performRelease");
        try {
            System.clearProperty("performRelease");
            assertFalse(TestUtil.isReleaseMode());

            System.setProperty("performRelease", "false");
            assertFalse(TestUtil.isReleaseMode());

            System.setProperty("performRelease", "TrUe"); // case‑insensitive parsing
            assertTrue(TestUtil.isReleaseMode());

            System.setProperty("performRelease", "invalidBoolean");
            // Boolean.parseBoolean returns false for any value other than "true" (ignoring case)
            assertFalse(TestUtil.isReleaseMode());
        } finally {
            // restore original value
            if (original != null) {
                System.setProperty("performRelease", original);
            } else {
                System.clearProperty("performRelease");
            }
        }
    }
}
