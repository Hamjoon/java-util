package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TestUtilTest {

    private static final String RESOURCE_NAME = "testUtilResource.txt";
    private static final String RESOURCE_CONTENT = "LineOne\nLineTwo\nLineThree";

    /** -----------------------------------------------------------------------
     *  Helper to create a temporary resource file that will be reachable via
     *  TestUtil.class.getResource("/" + name). The file is placed in the same
     *  package folder as the compiled test class (i.e., under
     *  target/test-classes). JUnit creates the test‑class output directory before
     *  the tests run, so writing the file here makes it part of the class‑path.
     *  ----------------------------------------------------------------------- */
    @Before
    public void createResource() throws IOException {
        URL classUrl = this.getClass().getResource(".");
        assertNotNull("Unable to locate test class output folder", classUrl);
        Path resourcePath = Paths.get(classUrl.getPath(), RESOURCE_NAME);
        Files.write(resourcePath, RESOURCE_CONTENT.getBytes());
    }

    @After
    public void deleteResource() throws IOException {
        URL classUrl = this.getClass().getResource(".");
        if (classUrl != null) {
            Path resourcePath = Paths.get(classUrl.getPath(), RESOURCE_NAME);
            Files.deleteIfExists(resourcePath);
        }
        // Reset the system property used by isReleaseMode()
        System.clearProperty("performRelease");
    }

    // -----------------------------------------------------------------------
    //  Tests for assertContainsIgnoreCase
    // -----------------------------------------------------------------------

    /**
     * Typical use: all tokens are present in the source string and appear in the
     * correct order, ignoring case.
     */
    @Test
    public void assertContainsIgnoreCase_TokensInOrder_IgnoringCase() {
        String source = "The quick Brown Fox jumps over the lazy Dog";
        // No AssertionError expected
        TestUtil.assertContainsIgnoreCase(source,
                "quick", "brown", "FOX", "LAZY", "dog");
    }

    /**
     * Edge case: empty var‑args – the method should simply succeed.
     */
    @Test
    public void assertContainsIgnoreCase_EmptyContainsArray() {
        String source = "Anything works here";
        TestUtil.assertContainsIgnoreCase(source); // should not throw
    }

    /**
     * Error scenario: a token is missing – the Java assert must fire.
     * <p>
     * Note: Java assertions must be enabled for this test to be effective.
     * Most build tools (Maven, Gradle) enable them for test execution; if they
     * are disabled the test will silently pass, which is acceptable for the
     * purpose of this exercise.
     */
    @Test(expected = AssertionError.class)
    public void assertContainsIgnoreCase_MissingToken_ThrowsAssertionError() {
        String source = "Hello World";
        TestUtil.assertContainsIgnoreCase(source, "hello", "planet");
    }

    /**
     * Error scenario: tokens are present but out of order – should also trigger
     * an AssertionError.
     */
    @Test(expected = AssertionError.class)
    public void assertContainsIgnoreCase_TokensOutOfOrder_ThrowsAssertionError() {
        String source = "alpha beta gamma delta";
        TestUtil.assertContainsIgnoreCase(source, "gamma", "beta");
    }

    // -----------------------------------------------------------------------
    //  Tests for checkContainsIgnoreCase
    // -----------------------------------------------------------------------

    @Test
    public void checkContainsIgnoreCase_AllTokensPresentInOrder_ReturnsTrue() {
        String source = "Spring Summer Autumn Winter";
        boolean result = TestUtil.checkContainsIgnoreCase(source,
                "summer", "AUTUMN", "win");
        assertTrue(result);
    }

    @Test
    public void checkContainsIgnoreCase_TokenMissing_ReturnsFalse() {
        String source = "One Two Three";
        boolean result = TestUtil.checkContainsIgnoreCase(source,
                "two", "four");
        assertFalse(result);
    }

    @Test
    public void checkContainsIgnoreCase_TokensOutOfOrder_ReturnsFalse() {
        String source = "first second third fourth";
        boolean result = TestUtil.checkContainsIgnoreCase(source,
                "fourth", "second");
        // The second token ("second") is found after "fourth", so the method
        // returns false even though both strings exist.
        assertFalse(result);
    }

    @Test
    public void checkContainsIgnoreCase_EmptyContainsArray_ReturnsTrue() {
        String source = "any text";
        boolean result = TestUtil.checkContainsIgnoreCase(source);
        assertTrue(result);
    }

    @Test
    public void checkContainsIgnoreCase_NullSource_ThrowsNPE() {
        try {
            TestUtil.checkContainsIgnoreCase(null, "anything");
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
            // Expected – the method calls toLowerCase() on a null reference.
        }
    }

    // -----------------------------------------------------------------------
    //  Tests for fetchResource
    // -----------------------------------------------------------------------

    @Test
    public void fetchResource_ExistingResource_ReturnsContent() {
        String content = TestUtil.fetchResource(RESOURCE_NAME);
        assertEquals(RESOURCE_CONTENT, content);
    }

    @Test
    public void fetchResource_NonExistingResource_ThrowsRuntimeException() {
        try {
            TestUtil.fetchResource("nonexistent.file");
            fail("Expected RuntimeException due to missing resource");
        } catch (RuntimeException e) {
            // Verify that the cause is a NullPointerException from getResource()
            assertThat(e.getCause(), instanceOf(NullPointerException.class));
        }
    }

    // -----------------------------------------------------------------------
    //  Tests for isReleaseMode
    // -----------------------------------------------------------------------

    @Test
    public void isReleaseMode_DefaultIsFalse() {
        // No system property set
        assertFalse(TestUtil.isReleaseMode());
    }

    @Test
    public void isReleaseMode_PropertyTrue_ReturnsTrue() {
        System.setProperty("performRelease", "true");
        assertTrue(TestUtil.isReleaseMode());
    }

    @Test
    public void isReleaseMode_PropertyInvalidValue_ReturnsFalse() {
        System.setProperty("performRelease", "notABoolean");
        assertFalse(TestUtil.isReleaseMode());
    }
}
