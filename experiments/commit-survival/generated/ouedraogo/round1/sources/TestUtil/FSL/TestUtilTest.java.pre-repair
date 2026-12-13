package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TestUtilTest {

    /* -------------------------------------------------------
     * Tests for assertContainsIgnoreCase
     * ------------------------------------------------------- */

    @Test
    public void assertContainsIgnoreCase_BasicMatch() {
        // Simple case‑insensitive match, tokens appear in order
        TestUtil.assertContainsIgnoreCase("The quick brown fox", "quick", "BROWN", "fox");
    }

    @Test
    public void assertContainsIgnoreCase_TokenAtStartAndEnd() {
        TestUtil.assertContainsIgnoreCase("Start middle End", "Start", "End");
    }

    @Test
    public void assertContainsIgnoreCase_SingleToken() {
        TestUtil.assertContainsIgnoreCase("OnlyOneToken", "onlyonetoken");
    }

    @Test
    public void assertContainsIgnoreCase_EmptyContainsArray() {
        // No tokens to check – should never fail
        TestUtil.assertContainsIgnoreCase("Anything goes");
    }

    @Test
    public void assertContainsIgnoreCase_TokenWithSpecialCharacters() {
        String source = "Path: C:\\Temp\\file.txt; URL: http://example.com";
        TestUtil.assertContainsIgnoreCase(source, "c:\\temp\\file.txt", "HTTP://EXAMPLE.COM");
    }

    @Test
    public void assertContainsIgnoreCase_TokenAppearsMultipleTimes() {
        // The method only checks the first occurrence of each token in order
        String source = "abc abc abc";
        TestUtil.assertContainsIgnoreCase(source, "ABC", "abc");
    }

    @Test
    public void assertContainsIgnoreCase_FailureThrowsAssertionError() {
        String source = "The quick brown fox jumps over the lazy dog";
        try {
            TestUtil.assertContainsIgnoreCase(source, "quick", "cat");
            fail("Expected AssertionError because token 'cat' is missing");
        } catch (AssertionError e) {
            // The message should contain the missing token and the lower‑cased source
            assertThat(e.getMessage(), containsString("'cat' not found"));
            assertThat(e.getMessage(), containsString(source.toLowerCase()));
        }
    }

    @Test
    public void assertContainsIgnoreCase_TokenOutOfOrderFails() {
        String source = "first second third";
        try {
            TestUtil.assertContainsIgnoreCase(source, "third", "first");
            fail("Expected AssertionError because tokens are out of order");
        } catch (AssertionError e) {
            assertThat(e.getMessage(), containsString("'first' not found"));
        }
    }

    @Test
    public void assertContainsIgnoreCase_NullSourceCausesNPE() {
        try {
            TestUtil.assertContainsIgnoreCase(null, "anything");
            fail("Expected NullPointerException for null source");
        } catch (NullPointerException ignored) {
            // Expected – method does not guard against null source
        }
    }

    /* -------------------------------------------------------
     * Tests for checkContainsIgnoreCase
     * ------------------------------------------------------- */

    @Test
    public void checkContainsIgnoreCase_AllTokensPresentInOrder() {
        assertTrue(TestUtil.checkContainsIgnoreCase(
                "Java unit testing with JUnit", "java", "UNIT", "junit"));
    }

    @Test
    public void checkContainsIgnoreCase_TokenMissingReturnsFalse() {
        assertFalse(TestUtil.checkContainsIgnoreCase(
                "The rain in Spain stays mainly in the plain", "rain", "sun"));
    }

    @Test
    public void checkContainsIgnoreCase_TokenOutOfOrderReturnsFalse() {
        assertFalse(TestUtil.checkContainsIgnoreCase(
                "alpha beta gamma", "gamma", "alpha"));
    }

    @Test
    public void checkContainsIgnoreCase_EmptyContainsArrayReturnsTrue() {
        assertTrue(TestUtil.checkContainsIgnoreCase("anything"));
    }

    @Test
    public void checkContainsIgnoreCase_EmptySourceWithNonEmptyTokensReturnsFalse() {
        assertFalse(TestUtil.checkContainsIgnoreCase("", "nonempty"));
    }

    @Test
    public void checkContainsIgnoreCase_SourceAndTokensEmptyReturnsTrue() {
        assertTrue(TestUtil.checkContainsIgnoreCase("", new String[0]));
    }

    @Test
    public void checkContainsIgnoreCase_TokensWithSpecialChars() {
        String source = "email@example.com; path=/usr/local/bin";
        assertTrue(TestUtil.checkContainsIgnoreCase(source, "EMAIL@EXAMPLE.COM", "/USR/LOCAL"));
    }

    @Test
    public void checkContainsIgnoreCase_NullSourceThrowsNPE() {
        try {
            TestUtil.checkContainsIgnoreCase(null, "something");
            fail("Expected NullPointerException for null source");
        } catch (NullPointerException ignored) {
            // Expected
        }
    }

    /* -------------------------------------------------------
     * Tests for fetchResource
     * ------------------------------------------------------- */

    /**
     * A simple text file placed under src/test/resources/com/cedarsoftware/util/
     * named {@code sample.txt} with the exact content:
     *
     * <pre>
     * Hello, TestUtil!
     * This is a multi‑line file.
     * </pre>
     */
    @Test
    public void fetchResource_ExistingResourceReturnsContent() {
        String expected = "Hello, TestUtil!\nThis is a multi-line file.\n";
        String actual = TestUtil.fetchResource("sample.txt");
        assertEquals(expected, actual);
    }

    @Test
    public void fetchResource_NonExistingResourceThrowsRuntimeException() {
        try {
            TestUtil.fetchResource("does-not-exist.txt");
            fail("Expected RuntimeException because the resource does not exist");
        } catch (RuntimeException e) {
            // The cause should be a NullPointerException or a URISyntaxException
            // depending on the JDK's handling of getResource returning null.
            assertNotNull(e.getCause());
        }
    }

    @Test
    public void fetchResource_ResourceWithUnicodeCharacters() {
        // The file {@code unicode.txt} contains a single line:  "Café Münchner Kindl ☕"
        String expected = "Café Münchner Kindl ☕\n";
        String actual = TestUtil.fetchResource("unicode.txt");
        assertEquals(expected, actual);
    }

    @Test
    public void fetchResource_EmptyFileReturnsEmptyString() {
        // The file {@code empty.txt} is zero bytes long.
        String content = TestUtil.fetchResource("empty.txt");
        assertEquals("", content);
    }
}
