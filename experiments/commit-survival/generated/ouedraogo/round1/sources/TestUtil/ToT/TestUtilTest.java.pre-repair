package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.Assert.*;

public class TestUtilTest {

    /* -------------------------------------------------------------------------
     *  Tests for assertContainsIgnoreCase
     * ------------------------------------------------------------------------- */

    @Test
    public void assertContainsIgnoreCase_basicSuccess() {
        String source = "The quick brown Fox jumps over the lazy Dog.";
        // order is important, case is ignored
        TestUtil.assertContainsIgnoreCase(source, "quick", "FOX", "dog");
    }

    @Test(expected = AssertionError.class)
    public void assertContainsIgnoreCase_missingToken() {
        String source = "Hello world, this is a test.";
        // "absent" does not exist – should trigger an AssertionError
        TestUtil.assertContainsIgnoreCase(source, "hello", "absent");
    }

    @Test(expected = AssertionError.class)
    public void assertContainsIgnoreCase_wrongOrder() {
        String source = "Alpha Bravo Charlie Delta";
        // tokens are present but in wrong order (Delta before Bravo)
        TestUtil.assertContainsIgnoreCase(source, "Alpha", "Delta", "Bravo");
    }

    @Test
    public void assertContainsIgnoreCase_emptyContainsArray() {
        // No tokens to check – should pass trivially
        TestUtil.assertContainsIgnoreCase("any string");
    }

    @Test(expected = NullPointerException.class)
    public void assertContainsIgnoreCase_nullSource() {
        TestUtil.assertContainsIgnoreCase(null, "anything");
    }

    @Test(expected = NullPointerException.class)
    public void assertContainsIgnoreCase_nullToken() {
        TestUtil.assertContainsIgnoreCase("some text", (String) null);
    }

    /* -------------------------------------------------------------------------
     *  Tests for checkContainsIgnoreCase
     * ------------------------------------------------------------------------- */

    @Test
    public void checkContainsIgnoreCase_allPresentInOrder() {
        String source = "One Two Three Four Five";
        assertTrue(TestUtil.checkContainsIgnoreCase(source, "one", "THREE", "five"));
    }

    @Test
    public void checkContainsIgnoreCase_missingTokenReturnsFalse() {
        String source = "Apple Banana Cherry";
        assertFalse(TestUtil.checkContainsIgnoreCase(source, "banana", "durian"));
    }

    @Test
    public void checkContainsIgnoreCase_wrongOrderReturnsFalse() {
        String source = "red green blue";
        // tokens exist but order is reversed
        assertFalse(TestUtil.checkContainsIgnoreCase(source, "blue", "red"));
    }

    @Test
    public void checkContainsIgnoreCase_emptyContainsArrayReturnsTrue() {
        // No tokens to verify – definitionally true
        assertTrue(TestUtil.checkContainsIgnoreCase("whatever"));
    }

    @Test(expected = NullPointerException.class)
    public void checkContainsIgnoreCase_nullSource() {
        TestUtil.checkContainsIgnoreCase(null, "something");
    }

    @Test(expected = NullPointerException.class)
    public void checkContainsIgnoreCase_nullToken() {
        TestUtil.checkContainsIgnoreCase("some text", (String) null);
    }

    /* -------------------------------------------------------------------------
     *  Tests for fetchResource
     * ------------------------------------------------------------------------- */

    /**
     * Helper that creates a temporary text file on the classpath (under the test‑resources
     * directory) so that {@link TestUtil#fetchResource(String)} can read it.
     * The file is created only once per test run.
     */
    private static final String TEST_RESOURCE_NAME = "test-util-resource.txt";

    static {
        // Ensure the resource exists on the classpath before any test runs.
        // The file is placed in the same package as TestUtil (i.e., root of the test‑resources).
        try {
            URL location = TestUtil.class.getProtectionDomain().getCodeSource().getLocation();
            Path root = Paths.get(location.toURI());
            Path resource = root.resolve(TEST_RESOURCE_NAME);
            if (!Files.exists(resource)) {
                Files.write(resource, "Line1\nLine2\nLine3".getBytes());
            }
        } catch (Exception e) {
            // If we cannot create the resource, the related test will fail, which is acceptable.
            throw new RuntimeException(e);
        }
    }

    @Test
    public void fetchResource_successfulRead() {
        String content = TestUtil.fetchResource(TEST_RESOURCE_NAME);
        assertNotNull("Content should not be null", content);
        // The content we wrote in the static initializer contains three lines.
        assertTrue("Content should contain \"Line1\"", content.contains("Line1"));
        assertTrue("Content should contain \"Line2\"", content.contains("Line2"));
        assertTrue("Content should contain \"Line3\"", content.contains("Line3"));
    }

    @Test(expected = RuntimeException.class)
    public void fetchResource_nonExistentResourceThrows() {
        // This name does not correspond to any file on the classpath.
        TestUtil.fetchResource("this-file-does-not-exist-xyz.txt");
    }

    @Test(expected = RuntimeException.class)
    public void fetchResource_nullNameThrows() {
        // Passing null will cause a NullPointerException inside fetchResource,
        // which is wrapped in a RuntimeException.
        TestUtil.fetchResource(null);
    }
}
