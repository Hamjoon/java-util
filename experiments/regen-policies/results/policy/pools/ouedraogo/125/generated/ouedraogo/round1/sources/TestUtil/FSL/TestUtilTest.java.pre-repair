package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TestUtilTest {

    private String originalPerformRelease;

    @Before
    public void saveSystemProperty() {
        originalPerformRelease = System.getProperty("performRelease");
    }

    @After
    public void restoreSystemProperty() {
        if (originalPerformRelease != null) {
            System.setProperty("performRelease", originalPerformRelease);
        } else {
            System.clearProperty("performRelease");
        }
    }

    /* -----------------------------------------------------------------
     * Tests for assertContainsIgnoreCase
     * ----------------------------------------------------------------- */

    @Test
    public void assertContainsIgnoreCase_PassesWhenAllTokensPresentInOrder_IgnoringCase() {
        // normal case – tokens are present and in the correct order
        TestUtil.assertContainsIgnoreCase(
                "The quick Brown fox jumps over the lazy dog",
                "quick", "BROWN", "LAZY");
        // if no exception is thrown the test passes
    }

    @Test(expected = AssertionError.class)
    public void assertContainsIgnoreCase_FailsWhenTokenMissing() {
        // token "cat" does not exist – should trigger an AssertionError
        TestUtil.assertContainsIgnoreCase(
                "The quick brown fox", "quick", "cat");
    }

    @Test(expected = AssertionError.class)
    public void assertContainsIgnoreCase_FailsWhenOrderIsWrong() {
        // tokens are present but the order is reversed – should fail
        TestUtil.assertContainsIgnoreCase(
                "alpha beta gamma", "gamma", "alpha");
    }

    @Test
    public void assertContainsIgnoreCase_EmptyContainsArrayDoesNotThrow() {
        // an empty var‑args list means nothing to check – should succeed
        TestUtil.assertContainsIgnoreCase("any string");
    }

    /* -----------------------------------------------------------------
     * Tests for checkContainsIgnoreCase
     * ----------------------------------------------------------------- */

    @Test
    public void checkContainsIgnoreCase_ReturnsTrueWhenAllTokensPresentInOrder_IgnoringCase() {
        boolean result = TestUtil.checkContainsIgnoreCase(
                "Java unit testing is powerful", "java", "UNIT", "POWERFUL");
        assertTrue(result);
    }

    @Test
    public void checkContainsIgnoreCase_ReturnsFalseWhenTokenMissing() {
        boolean result = TestUtil.checkContainsIgnoreCase(
                "Hello world", "hello", "planet");
        assertFalse(result);
    }

    @Test
    public void checkContainsIgnoreCase_ReturnsFalseWhenOrderIsWrong() {
        boolean result = TestUtil.checkContainsIgnoreCase(
                "first second third", "third", "first");
        assertFalse(result);
    }

    @Test
    public void checkContainsIgnoreCase_ReturnsTrueForEmptyContainsArray() {
        boolean result = TestUtil.checkContainsIgnoreCase("some source");
        assertTrue(result);
    }

    /* -----------------------------------------------------------------
     * Tests for fetchResource
     * ----------------------------------------------------------------- */

    @Test
    public void fetchResource_ReturnsFileContentWhenResourceExists() {
        // The test project must contain a resource file at src/test/resources/sample.txt
        // with the exact content "sample content".
        String content = TestUtil.fetchResource("sample.txt");
        assertThat(content, is("sample content"));
    }

    @Test
    public void fetchResource_ThrowsRuntimeExceptionWhenResourceIsMissing() {
        try {
            TestUtil.fetchResource("non‑existent‑resource.txt");
            fail("Expected RuntimeException because the resource does not exist");
        } catch (RuntimeException e) {
            // The cause should be a NullPointerException or URISyntaxException wrapped inside
            assertThat(e.getCause(), notNullValue());
        }
    }

    /* -----------------------------------------------------------------
     * Tests for isReleaseMode
     * ----------------------------------------------------------------- */

    @Test
    public void isReleaseMode_ReturnsTrueWhenSystemPropertyIsTrue() {
        System.setProperty("performRelease", "true");
        assertTrue(TestUtil.isReleaseMode());
    }

    @Test
    public void isReleaseMode_ReturnsFalseWhenSystemPropertyIsFalse() {
        System.setProperty("performRelease", "false");
        assertFalse(TestUtil.isReleaseMode());
    }

    @Test
    public void isReleaseMode_ReturnsFalseWhenPropertyIsAbsent() {
        System.clearProperty("performRelease");
        assertFalse(TestUtil.isReleaseMode());
    }
}
