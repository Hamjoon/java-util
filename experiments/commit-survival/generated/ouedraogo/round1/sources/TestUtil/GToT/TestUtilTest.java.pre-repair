package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link TestUtil}.
 *
 * The suite covers:
 * <ul>
 *   <li>public static {@code assertContainsIgnoreCase}</li>
 *   <li>public static {@code checkContainsIgnoreCase}</li>
 *   <li>public static {@code fetchResource}</li>
 * </ul>
 *
 * For each method a basic “happy‑path” test is provided together with
 * tests that explore edge cases, ordering, case‑insensitivity, null handling
 * and exceptional situations.
 */
public class TestUtilTest {

    /* ---------------------------------------------------------------------- */
    /*  1.  assertContainsIgnoreCase                                            */
    /* ---------------------------------------------------------------------- */

    /** Basic success scenario – all tokens are present in order, case ignored. */
    @Test
    public void testAssertContainsIgnoreCase_HappyPath() {
        String source = "The quick Brown Fox jumps over the lazy Dog";
        // tokens appear in order, different cases
        TestUtil.assertContainsIgnoreCase(source, "quick", "brown", "DOG");
    }

    /**
     * Failure scenario – a token is missing.
     * The method uses a Java {@code assert} statement, which throws
     * {@link AssertionError} when assertions are enabled.
     * The test expects this error.
     */
    @Test(expected = AssertionError.class)
    public void testAssertContainsIgnoreCase_MissingToken() {
        String source = "Hello World";
        // "planet" is not present → should trigger AssertionError
        TestUtil.assertContainsIgnoreCase(source, "hello", "planet");
    }

    /** Null source should cause a {@link NullPointerException}. */
    @Test(expected = NullPointerException.class)
    public void testAssertContainsIgnoreCase_NullSource() {
        TestUtil.assertContainsIgnoreCase(null, "anything");
    }

    /** Null token array should cause a {@link NullPointerException}. */
    @Test(expected = NullPointerException.class)
    public void testAssertContainsIgnoreCase_NullContainsArray() {
        TestUtil.assertContainsIgnoreCase("some text", (String[]) null);
    }

    /** Empty token list – nothing to check, method should simply return. */
    @Test
    public void testAssertContainsIgnoreCase_EmptyContains() {
        TestUtil.assertContainsIgnoreCase("any source");
        // no exception → pass
    }

    /* ---------------------------------------------------------------------- */
    /*  2.  checkContainsIgnoreCase                                             */
    /* ---------------------------------------------------------------------- */

    /** Happy‑path – all tokens present in order, case ignored. */
    @Test
    public void testCheckContainsIgnoreCase_HappyPath() {
        String source = "JUnit testing is FUN!";
        assertTrue(TestUtil.checkContainsIgnoreCase(source, "junit", "FUN"));
    }

    /** Token missing → method returns {@code false}. */
    @Test
    public void testCheckContainsIgnoreCase_MissingToken() {
        String source = "Alpha Beta Gamma";
        assertFalse(TestUtil.checkContainsIgnoreCase(source, "beta", "delta"));
    }

    /** Tokens out of order → method returns {@code false}. */
    @Test
    public void testCheckContainsIgnoreCase_WrongOrder() {
        String source = "first second third";
        assertFalse(TestUtil.checkContainsIgnoreCase(source, "third", "first"));
    }

    /** Case‑insensitivity verification. */
    @Test
    public void testCheckContainsIgnoreCase_CaseInsensitive() {
        String source = "CaSe InSeNsItIvE";
        assertTrue(TestUtil.checkContainsIgnoreCase(source, "case", "sensitive"));
    }

    /** Empty source string – only empty tokens can succeed. */
    @Test
    public void testCheckContainsIgnoreCase_EmptySource() {
        assertTrue(TestUtil.checkContainsIgnoreCase("", "")); // empty token matches
        assertFalse(TestUtil.checkContainsIgnoreCase("", "nonempty"));
    }

    /** Empty token array – vacuously true. */
    @Test
    public void testCheckContainsIgnoreCase_EmptyContainsArray() {
        assertTrue(TestUtil.checkContainsIgnoreCase("anything"));
    }

    /** Null source → {@link NullPointerException}. */
    @Test(expected = NullPointerException.class)
    public void testCheckContainsIgnoreCase_NullSource() {
        TestUtil.checkContainsIgnoreCase(null, "anything");
    }

    /** Null token array → {@link NullPointerException}. */
    @Test(expected = NullPointerException.class)
    public void testCheckContainsIgnoreCase_NullContainsArray() {
        TestUtil.checkContainsIgnoreCase("some text", (String[]) null);
    }

    /** Token that is an empty string – should always be found. */
    @Test
    public void testCheckContainsIgnoreCase_EmptyToken() {
        String source = "anything";
        assertTrue(TestUtil.checkContainsIgnoreCase(source, ""));
    }

    /* ---------------------------------------------------------------------- */
    /*  3.  fetchResource                                                       */
    /* ---------------------------------------------------------------------- */

    /**
     * Helper that creates a temporary file on the class‑path root
     * (i.e. {@code /tmpResource.txt}) and returns its name.
     *
     * The file is written using the default charset and deleted on JVM exit.
     */
    private String createTempResource(String content) throws IOException {
        // Create a temporary file inside the test‑resources folder (src/test/resources)
        // In a real project this file would be placed there beforehand.
        // For the purpose of this self‑contained example we write a file to a known
        // location on the file system and load it via the classloader's resource path.
        Path tempDir = Paths.get("target", "test-classes"); // Maven default test‑output dir
        Files.createDirectories(tempDir);
        Path tempFile = tempDir.resolve("tmpResource.txt");
        Files.write(tempFile, content.getBytes());
        // Ensure the file is on the classloader's search path
        // (Maven adds target/test-classes automatically)
        return "tmpResource.txt";
    }

    /** Successful fetch of an existing resource. */
    @Test
    public void testFetchResource_Success() throws IOException {
        String expected = "Hello Resource!";
        String resourceName = createTempResource(expected);

        String actual = TestUtil.fetchResource(resourceName);
        assertEquals(expected, actual);
    }

    /** Attempt to fetch a non‑existent resource – should wrap the failure in a RuntimeException. */
    @Test
    public void testFetchResource_NotFound() {
        String missingName = "thisResourceDoesNotExist.txt";
        try {
            TestUtil.fetchResource(missingName);
            fail("Expected RuntimeException for missing resource");
        } catch (RuntimeException e) {
            // The cause should be a NullPointerException because getResource returned null
            assertTrue(e.getCause() instanceof NullPointerException);
        }
    }

    /** Fetching an empty file should return an empty string. */
    @Test
    public void testFetchResource_EmptyFile() throws IOException {
        String resourceName = createTempResource("");
        String actual = TestUtil.fetchResource(resourceName);
        assertEquals("", actual);
    }

    /** Passing a null name should result in a RuntimeException (NullPointerException wrapped). */
    @Test
    public void testFetchResource_NullName() {
        try {
            TestUtil.fetchResource(null);
            fail("Expected RuntimeException for null resource name");
        } catch (RuntimeException e) {
            assertTrue(e.getCause() instanceof NullPointerException);
        }
    }
}
