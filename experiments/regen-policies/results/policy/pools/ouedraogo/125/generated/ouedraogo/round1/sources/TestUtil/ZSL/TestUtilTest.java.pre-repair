package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Comprehensive JUnit‑4 test suite for {@link TestUtil}.
 */
public class TestUtilTest {

    /* --------------------------------------------------------------------- *
     *  Tests for assertContainsIgnoreCase
     * --------------------------------------------------------------------- */

    @Test
    public void assertContainsIgnoreCase_matchesRegardlessOfCaseAndOrder() {
        String source = "The quick brown Fox jumps over the lazy Dog.";
        // All tokens are present, order is correct, case does not matter.
        TestUtil.assertContainsIgnoreCase(source, "quick", "FOX", "lazy dog");
    }

    @Test(expected = AssertionError.class)
    public void assertContainsIgnoreCase_throwsWhenTokenMissing() {
        String source = "Hello world, this is a test.";
        // "MISSING" does not exist → an AssertionError should be thrown.
        TestUtil.assertContainsIgnoreCase(source, "hello", "MISSING");
    }

    /* --------------------------------------------------------------------- *
     *  Tests for checkContainsIgnoreCase
     * --------------------------------------------------------------------- */

    @Test
    public void checkContainsIgnoreCase_returnsTrueWhenAllTokensPresentInOrder() {
        String source = "Alpha Beta Gamma Delta";

        assertTrue(TestUtil.checkContainsIgnoreCase(source, "alpha"));
        assertTrue(TestUtil.checkContainsIgnoreCase(source, "ALPHA", "gamma"));
        assertTrue(TestUtil.checkContainsIgnoreCase(source, "beta", "delta"));
    }

    @Test
    public void checkContainsIgnoreCase_returnsFalseWhenAP tokenIsMissing() {
        String source = "One Two Three";

        // "four" is not present → false
        assertFalse(TestUtil.checkContainsIgnoreCase(source, "two", "four"));
    }

    @Test
    public void checkContainsIgnoreCase_returnsFalseWhenOrderIsIncorrect() {
        String source = "first second third";

        // "third" appears after "second" in the source, but we ask for third before second → false
        assertFalse(TestUtil.checkContainsIgnoreCase(source, "third", "second"));
    }

    @Test
    public void checkContainsIgnoreCase_isCaseInsensitive() {
        String source = "CaseInsensitiveCheck";

        assertTrue(TestUtil.checkContainsIgnoreCase(source, "caseinsensitive"));
        assertTrue(TestUtil.checkContainsIgnoreCase(source, "CHECK"));
        assertTrue(TestUtil.checkContainsIgnoreCase(source, "case", "CHECK"));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for fetchResource
     * --------------------------------------------------------------------- */

    @Test
    public void fetchResource_readsFileThatExistsOnClasspath() throws IOException, URISyntaxException {
        // Resolve the root of the class‑path where TestUtil looks for resources.
        Path classpathRoot = Paths.get(TestUtil.class.getResource("/").toURI());

        // Create a temporary file inside that root – it will be visible to getResource().
        Path temp = Files.createTempFile(classpathRoot, "tempResource", ".txt");
        try {
            String expected = "Content for fetchResource test.";
            Files.write(temp, expected.getBytes());

            // fetchResource expects just the file name (no leading slash)
            String actual = TestUtil.fetchResource(temp.getFileName().toString());

            assertEquals("The content read from the resource must match what was written.", expected, actual);
        } finally {
            // Clean up the temporary file to avoid polluting the class‑path.
            Files.deleteIfExists(temp);
        }
    }

    @Test(expected = RuntimeException.class)
    public void fetchResource_throwsWhenResourceDoesNotExist() {
        // This file name is highly unlikely to exist on the class‑path.
        TestUtil.fetchResource("non‑existent‑resource‑12345.txt");
    }

    /* --------------------------------------------------------------------- *
     *  Tests for isReleaseMode
     * --------------------------------------------------------------------- */

    @Test
    public void isReleaseMode_defaultsToFalseWhenPropertyMissing() {
        System.clearProperty("performRelease");
        assertFalse("Default release mode should be false.", TestUtil.isReleaseMode());
    }

    @Test
    public void isReleaseMode_returnsTrueWhenSystemPropertyIsTrue() {
        System.setProperty("performRelease", "true");
        try {
            assertTrue("Release mode should be true when property is set to true.", TestUtil.isReleaseMode());
        } finally {
            // Reset to avoid side‑effects for other tests.
            System.setProperty("performRelease", "false");
        }
    }

    @Test
    public void isReleaseMode_returnsFalseWhenSystemPropertyIsFalseOrInvalid() {
        System.setProperty("performRelease", "false");
        assertFalse(TestUtil.isReleaseMode());

        System.setProperty("performRelease", "notABoolean");
        assertFalse(TestUtil.isReleaseMode());

        System.clearProperty("performRelease");
        assertFalse(TestUtil.isReleaseMode());
    }
}
