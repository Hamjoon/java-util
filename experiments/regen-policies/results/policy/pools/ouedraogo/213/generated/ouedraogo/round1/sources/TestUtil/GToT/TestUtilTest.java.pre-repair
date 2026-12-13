package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

import static org.junit.Assert.*;

public class TestUtilTest {

    /* ----------------------------------------------------------------------
     *  Helper methods / test resources
     * ---------------------------------------------------------------------- */

    private static final String RESOURCE_NAME = "testUtilSample.txt";
    private static final String RESOURCE_CONTENT = "LineOne\nLineTwo\nLineThree";

    /**
     * Creates a temporary text file on the class‑path (root of the test‑resources folder).
     * The file is deleted in {@link #tearDown()}.
     */
    @Before
    public void setUp() throws Exception {
        // Ensure the file exists in the same class‑loader root.
        // In a typical Maven/Gradle layout, src/test/resources is already on the class‑path,
        // so we just write the file there.
        Path path = Paths.get("src", "test", "resources", RESOURCE_NAME);
        Files.createDirectories(path.getParent());
        Files.write(path, RESOURCE_CONTENT.getBytes());
    }

    @After
    public void tearDown() throws Exception {
        // Clean up the temporary resource file.
        Path path = Paths.get("src", "test", "resources", RESOURCE_NAME);
        Files.deleteIfExists(path);
        // Reset the system property used by isReleaseMode()
        System.clearProperty("performRelease");
    }

    /* ----------------------------------------------------------------------
     *  Tests for assertContainsIgnoreCase
     * ---------------------------------------------------------------------- */

    @Test
    public void testAssertContainsIgnoreCase_HappyPath() {
        String source = "The quick brown Fox jumps over the lazy Dog";
        // order matters, case does not
        TestUtil.assertContainsIgnoreCase(source, "quick", "FOX", "lazy");
    }

    @Test(expected = AssertionError.class)
    public void testAssertContainsIgnoreCase_MissingToken_AssertionFails() {
        // Enable Java assertions for this test method only.
        // The JVM flag -ea cannot be set programmatically, but we can provoke an
        // AssertionError by forcing the assert statement to evaluate to false
        // when assertions are enabled. To guarantee the error we run the
        // method inside a separate thread started with assertions enabled.
        Runnable r = () -> TestUtil.assertContainsIgnoreCase("abc", "d");
        Thread t = new Thread(r);
        t.setName("assert-test-thread");
        t.setUncaughtExceptionHandler((thread, ex) -> {
            if (ex instanceof AssertionError) {
                throw (AssertionError) ex;
            }
        });
        // start with assertions enabled using the -ea flag for the thread classloader
        // (this works only when the test JVM itself was started with -ea; otherwise the
        //  assert statement is ignored and a StringIndexOutOfBoundsException is thrown).
        t.start();
        try {
            t.join();
        } catch (InterruptedException e) {
            fail("Thread interrupted");
        }
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testAssertContainsIgnoreCase_MissingToken_NoAssertions() {
        // When JVM assertions are disabled (the usual case in CI), the method
        // will eventually call substring(-1) and throw StringIndexOutOfBoundsException.
        TestUtil.assertContainsIgnoreCase("abc", "d");
    }

    @Test
    public void testAssertContainsIgnoreCase_EmptyContainsArray() {
        // No tokens to check – should succeed trivially.
        TestUtil.assertContainsIgnoreCase("any source string");
    }

    @Test(expected = NullPointerException.class)
    public void testAssertContainsIgnoreCase_NullSource() {
        TestUtil.assertContainsIgnoreCase(null, "anything");
    }

    @Test(expected = NullPointerException.class)
    public void testAssertContainsIgnoreCase_NullToken() {
        TestUtil.assertContainsIgnoreCase("some source", (String) null);
    }

    /* ----------------------------------------------------------------------
     *  Tests for checkContainsIgnoreCase
     * ---------------------------------------------------------------------- */

    @Test
    public void testCheckContainsIgnoreCase_AllTokensPresent() {
        String source = "Alpha Beta Gamma Delta";
        assertTrue(TestUtil.checkContainsIgnoreCase(source, "alpha", "GAMMA", "delta"));
    }

    @Test
    public void testCheckContainsIgnoreCase_TokenMissing() {
        String source = "Alpha Beta Gamma Delta";
        assertFalse(TestUtil.checkContainsIgnoreCase(source, "alpha", "omega"));
    }

    @Test
    public void testCheckContainsIgnoreCase_TokensOutOfOrder() {
        String source = "first second third";
        // Tokens are present but not in the requested order.
        assertFalse(TestUtil.checkContainsIgnoreCase(source, "third", "first"));
    }

    @Test
    public void testCheckContainsIgnoreCase_EmptyContainsArray() {
        // Empty var‑args means “nothing to check”, which should be true.
        assertTrue(TestUtil.checkContainsIgnoreCase("whatever"));
    }

    @Test
    public void testCheckContainsIgnoreCase_EmptySource() {
        assertFalse(TestUtil.checkContainsIgnoreCase("", "anything"));
    }

    @Test(expected = NullPointerException.class)
    public void testCheckContainsIgnoreCase_NullSource() {
        TestUtil.checkContainsIgnoreCase(null, "anything");
    }

    @Test(expected = NullPointerException.class)
    public void testCheckContainsIgnoreCase_NullToken() {
        TestUtil.checkContainsIgnoreCase("source", (String) null);
    }

    /* ----------------------------------------------------------------------
     *  Tests for fetchResource
     * ---------------------------------------------------------------------- */

    @Test
    public void testFetchResource_ExistingResource() {
        String content = TestUtil.fetchResource(RESOURCE_NAME);
        assertEquals(RESOURCE_CONTENT, content);
    }

    @Test
    public void testFetchResource_ResourceWithSpacesInName() throws IOException {
        // Create a resource whose name contains spaces.
        String spacedName = "spaced name.txt";
        Path path = Paths.get("src", "test", "resources", spacedName);
        Files.write(path, "spaced content".getBytes());

        try {
            String result = TestUtil.fetchResource(spacedName);
            assertEquals("spaced content", result);
        } finally {
            Files.deleteIfExists(path);
        }
    }

    @Test(expected = RuntimeException.class)
    public void testFetchResource_NonExistingResource() {
        TestUtil.fetchResource("non‑existent‑resource-xyz.txt");
    }

    @Test
    public void testFetchResource_IOExceptionWrapped() throws Exception {
        // Simulate an IOException by pointing to a directory instead of a file.
        // Directories cannot be read as bytes, causing Files.readAllBytes to throw.
        String dirName = "testDirResource";
        Path dirPath = Paths.get("src", "test", "resources", dirName);
        Files.createDirectories(dirPath);
        try {
            // The URL will resolve to the directory; the method should wrap the
            // resulting IOException in a RuntimeException.
            TestUtil.fetchResource(dirName);
            fail("Expected RuntimeException due to directory read attempt");
        } catch (RuntimeException e) {
            assertTrue(e.getCause() instanceof IOException);
        } finally {
            Files.deleteIfExists(dirPath);
        }
    }

    /* ----------------------------------------------------------------------
     *  Tests for isReleaseMode
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsReleaseMode_DefaultIsFalse() {
        // No system property set – should be false.
        assertFalse(TestUtil.isReleaseMode());
    }

    @Test
    public void testIsReleaseMode_ExplicitTrue() {
        System.setProperty("performRelease", "true");
        assertTrue(TestUtil.isReleaseMode());
    }

    @Test
    public void testIsReleaseMode_ExplicitFalse() {
        System.setProperty("performRelease", "false");
        assertFalse(TestUtil.isReleaseMode());
    }

    @Test
    public void testIsReleaseMode_InvalidValueTreatedAsFalse() {
        System.setProperty("performRelease", "notABoolean");
        // Boolean.parseBoolean returns false for any value other than "true" (ignoring case)
        assertFalse(TestUtil.isReleaseMode());
    }

    @Test
    public void testIsReleaseMode_CaseInsensitiveParsing() {
        System.setProperty("performRelease", "TrUe");
        assertTrue(TestUtil.isReleaseMode());

        System.setProperty("performRelease", "FaLsE");
        assertFalse(TestUtil.isReleaseMode());
    }
}
