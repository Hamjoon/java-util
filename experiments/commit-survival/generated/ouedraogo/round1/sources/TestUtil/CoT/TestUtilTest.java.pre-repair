package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Unit tests for {@link TestUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal behaviour of each public method.</li>
 *   <li>Edge‑case handling such as empty inputs, null values and out‑of‑order tokens.</li>
 *   <li>Exception scenarios (e.g. missing resources, assertion failures).</li>
 * </ul>
 */
public class TestUtilTest {

    /* --------------------------------------------------------------------- */
    /*  Tests for assertContainsIgnoreCase                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void assertContainsIgnoreCase_successfulMatch() {
        // source contains all tokens in the correct order, different case
        String source = "The quick Brown FOX jumps over the lazy dog";
        TestUtil.assertContainsIgnoreCase(source, "quick", "brown", "fox", "JUMPS");
        // No exception means the test passes
    }

    @Test(expected = AssertionError.class)
    public void assertContainsIgnoreCase_missingToken_throwsAssertionError() {
        String source = "Hello world, this is a test";
        // "absent" does not appear – should trigger the assert
        TestUtil.assertContainsIgnoreCase(source, "hello", "absent");
    }

    @Test(expected = AssertionError.class)
    public void assertContainsIgnoreCase_wrongOrder_throwsAssertionError() {
        String source = "first second third";
        // tokens are present but order is reversed
        TestUtil.assertContainsIgnoreCase(source, "third", "first");
    }

    @Test(expected = NullPointerException.class)
    public void assertContainsIgnoreCase_nullSource_throwsNPE() {
        TestUtil.assertContainsIgnoreCase(null, "anything");
    }

    @Test
    public void assertContainsIgnoreCase_emptyContainsArray_passes() {
        // No tokens to look for – should never fail
        TestUtil.assertContainsIgnoreCase("any string");
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for checkContainsIgnoreCase                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void checkContainsIgnoreCase_allTokensPresent_returnsTrue() {
        String source = "Alpha Beta Gamma Delta";
        assertTrue(TestUtil.checkContainsIgnoreCase(source, "alpha", "GAMMA"));
    }

    @Test
    public void checkContainsIgnoreCase_missingToken_returnsFalse() {
        String source = "one two three";
        assertFalse(TestUtil.checkContainsIgnoreCase(source, "two", "four"));
    }

    @Test
    public void checkContainsIgnoreCase_wrongOrder_returnsFalse() {
        String source = "a b c d e";
        // "e" appears after "c", but we ask for "e" before "c"
        assertFalse(TestUtil.checkContainsIgnoreCase(source, "e", "c"));
    }

    @Test
    public void checkContainsIgnoreCase_emptyContainsArray_returnsTrue() {
        String source = "anything";
        assertTrue(TestUtil.checkContainsIgnoreCase(source));
    }

    @Test
    public void checkContainsIgnoreCase_emptySource_andEmptyContains_returnsTrue() {
        assertTrue(TestUtil.checkContainsIgnoreCase("", new String[0]));
    }

    @Test
    public void checkContainsIgnoreCase_emptySource_andNonEmptyContains_returnsFalse() {
        assertFalse(TestUtil.checkContainsIgnoreCase("", "nonexistent"));
    }

    @Test(expected = NullPointerException.class)
    public void checkContainsIgnoreCase_nullSource_throwsNPE() {
        TestUtil.checkContainsIgnoreCase(null, "anything");
    }

    @Test(expected = NullPointerException.class)
    public void checkContainsIgnoreCase_nullElementInContains_throwsNPE() {
        TestUtil.checkContainsIgnoreCase("some text", "some", null);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for fetchResource                                               */
    /* --------------------------------------------------------------------- */

    /**
     * A small text file placed under {@code src/test/resources} named {@code test-resource.txt}
     * with the exact content {@code "resource content"}.
     *
     * The test verifies that {@code fetchResource} returns the file content unchanged.
     */
    @Test
    public void fetchResource_existingResource_returnsContent() throws IOException {
        // The resource must be on the classpath; located at the root ("/test-resource.txt")
        String expected = new String(Files.readAllBytes(
                Paths.get(TestUtil.class.getResource("/test-resource.txt").toURI())));

        String actual = TestUtil.fetchResource("test-resource.txt");
        assertEquals(expected, actual);
    }

    @Test
    public void fetchResource_missingResource_throwsRuntimeException() {
        try {
            TestUtil.fetchResource("non‑existent‑resource.txt");
            fail("Expected RuntimeException because resource does not exist");
        } catch (RuntimeException e) {
            // The cause should be a NullPointerException (url is null) or a URISyntaxException
            assertNotNull(e.getCause());
        }
    }

    @Test
    public void fetchResource_nullName_throwsRuntimeException() {
        try {
            TestUtil.fetchResource(null);
            fail("Expected RuntimeException because name is null");
        } catch (RuntimeException e) {
            // The underlying cause will be a NullPointerException when trying to build the path
            assertNotNull(e.getCause());
        }
    }
}
