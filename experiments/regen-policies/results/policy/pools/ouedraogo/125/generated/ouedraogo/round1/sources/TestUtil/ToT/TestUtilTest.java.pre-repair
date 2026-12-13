package com.cedarsoftware.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import static org.junit.Assert.*;

public class TestUtilTest {

    private static final String RESOURCE_NAME = "sample.txt";
    private static final String RESOURCE_CONTENT = "LineOne\nLineTwo\nLineThree";

    /***--------------------------------------------------------------
     *  Setup a real resource file in the test‑classpath.
     *  The file is created under the target test‑resources directory
     *  (src/test/resources/com/cedarsoftware/util) so that
     *  TestUtil.class.getResource("/") can locate it.
     *--------------------------------------------------------------*/
    @Before
    public void createTestResource() throws IOException {
        // Resolve the path where the compiled test resources live.
        // This works both from an IDE and from Maven/Gradle builds.
        Path resourcePath = Paths.get(
                "src", "test", "resources", "com", "cedarsoftware", "util", RESOURCE_NAME);
        Files.createDirectories(resourcePath.getParent());
        Files.write(resourcePath, RESOURCE_CONTENT.getBytes(),
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    /***--------------------------------------------------------------
     *  Clean up the temporary resource after the tests.
     *--------------------------------------------------------------*/
    @After
    public void deleteTestResource() throws IOException {
        Path resourcePath = Paths.get(
                "src", "test", "resources", "com", "cedarsoftware", "util", RESOURCE_NAME);
        Files.deleteIfExists(resourcePath);
    }

    /***--------------------------------------------------------------
     *  Tests for assertContainsIgnoreCase – happy path.
     *--------------------------------------------------------------*/
    @Test
    public void testAssertContainsIgnoreCase_HappyPath() {
        String source = "The quick BROWN fox jumps over the lazy DOG";
        // substrings are present, case‑insensitive, and in the correct order
        TestUtil.assertContainsIgnoreCase(source,
                "quick", "brown", "FOX", "lazy dog");
    }

    /***--------------------------------------------------------------
     *  Tests for assertContainsIgnoreCase – empty var‑args (no check).
     *--------------------------------------------------------------*/
    @Test
    public void testAssertContainsIgnoreCase_EmptyContains() {
        String source = "anything";
        // should simply return without throwing
        TestUtil.assertContainsIgnoreCase(source);
    }

    /***--------------------------------------------------------------
     *  Tests for checkContainsIgnoreCase – true case.
     *--------------------------------------------------------------*/
    @Test
    public void testCheckContainsIgnoreCase_True() {
        String source = "Alpha beta GAMMA delta epsilon";
        assertTrue(TestUtil.checkContainsIgnoreCase(source,
                "alpha", "GAMMA", "epsilon"));
    }

    /***--------------------------------------------------------------
     *  Tests for checkContainsIgnoreCase – false when a token is missing.
     *--------------------------------------------------------------*/
    @Test
    public void testCheckContainsIgnoreCase_MissingToken() {
        String source = "One Two Three";
        assertFalse(TestUtil.checkContainsIgnoreCase(source,
                "One", "Four"));
    }

    /***--------------------------------------------------------------
     *  Tests for checkContainsIgnoreCase – false when order is wrong.
     *--------------------------------------------------------------*/
    @Test
    public void testCheckContainsIgnoreCase_WrongOrder() {
        String source = "first middle last";
        // tokens exist but not in the required order
        assertFalse(TestUtil.checkContainsIgnoreCase(source,
                "last", "first"));
    }

    /***--------------------------------------------------------------
     *  Edge case: empty source string with non‑empty tokens – should be false.
     *--------------------------------------------------------------*/
    @Test
    public void testCheckContainsIgnoreCase_EmptySource() {
        String source = "";
        assertFalse(TestUtil.checkContainsIgnoreCase(source, "anything"));
    }

    /***--------------------------------------------------------------
     *  Edge case: empty source string with empty var‑args – should be true.
     *--------------------------------------------------------------*/
    @Test
    public void testCheckContainsIgnoreCase_EmptySourceAndEmptyContains() {
        String source = "";
        assertTrue(TestUtil.checkContainsIgnoreCase(source));
    }

    /***--------------------------------------------------------------
     *  Tests for fetchResource – successful read of an existing file.
     *--------------------------------------------------------------*/
    @Test
    public void testFetchResource_Success() {
        String result = TestUtil.fetchResource(RESOURCE_NAME);
        assertEquals(RESOURCE_CONTENT, result);
    }

    /***--------------------------------------------------------------
     *  Tests for fetchResource – resource not found should wrap in RuntimeException.
     *--------------------------------------------------------------*/
    @Test(expected = RuntimeException.class)
    public void testFetchResource_ResourceNotFound() {
        TestUtil.fetchResource("non‑existent‑resource.txt");
    }

    /***--------------------------------------------------------------
     *  Tests for isReleaseMode – default (property not set) returns false.
     *--------------------------------------------------------------*/
    @Test
    public void testIsReleaseMode_DefaultFalse() {
        // Ensure the property is cleared before the call
        System.clearProperty("performRelease");
        assertFalse(TestUtil.isReleaseMode());
    }

    /***--------------------------------------------------------------
     *  Tests for isReleaseMode – property set to true returns true.
     *--------------------------------------------------------------*/
    @Test
    public void testIsReleaseMode_TrueWhenPropertySet() {
        System.setProperty("performRelease", "true");
        try {
            assertTrue(TestUtil.isReleaseMode());
        } finally {
            // Clean up to avoid side‑effects for other tests
            System.clearProperty("performRelease");
        }
    }

    /***--------------------------------------------------------------
     *  Tests for isReleaseMode – property set to a non‑boolean value yields false.
     *--------------------------------------------------------------*/
    @Test
    public void testIsReleaseMode_NonBooleanValue() {
        System.setProperty("performRelease", "yes");
        try {
            assertFalse(TestUtil.isReleaseMode());
        } finally {
            System.clearProperty("performRelease");
        }
    }

    /***--------------------------------------------------------------
     *  Defensive test – passing null to assertContainsIgnoreCase should
     *  raise a NullPointerException (the method does not guard against null).
     *--------------------------------------------------------------*/
    @Test(expected = NullPointerException.class)
    public void testAssertContainsIgnoreCase_NullSource() {
        TestUtil.assertContainsIgnoreCase(null, "anything");
    }

    /***--------------------------------------------------------------
     *  Defensive test – passing null to checkContainsIgnoreCase should
     *  raise a NullPointerException.
     *--------------------------------------------------------------*/
    @Test(expected = NullPointerException.class)
    public void testCheckContainsIgnoreCase_NullSource() {
        TestUtil.checkContainsIgnoreCase(null, "anything");
    }
}
