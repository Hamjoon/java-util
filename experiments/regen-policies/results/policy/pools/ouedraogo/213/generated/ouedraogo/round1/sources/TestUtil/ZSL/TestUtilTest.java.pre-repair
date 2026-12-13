package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class TestUtilTest {

    private static final String SAMPLE_TEXT = "The quick Brown fox jumps over the lazy Dog";

    /*----------------------------------------------------------------------
     * Tests for assertContainsIgnoreCase
     *----------------------------------------------------------------------*/

    @Test
    public void testAssertContainsIgnoreCaseSuccess() {
        // All substrings present in order, mixed case
        TestUtil.assertContainsIgnoreCase(SAMPLE_TEXT,
                "quick", "BROWN", "fox", "jumps", "OVER", "lazy", "dog");
        // No exception means success
    }

    @Test
    public void testAssertContainsIgnoreCaseEmptyContains() {
        // Empty varargs should never fail
        TestUtil.assertContainsIgnoreCase(SAMPLE_TEXT);
    }

    @Test(expected = AssertionError.class)
    public void testAssertContainsIgnoreCaseMissingToken() {
        // "cat" does not exist in the source string
        TestUtil.assertContainsIgnoreCase(SAMPLE_TEXT, "quick", "cat");
    }

    @Test(expected = AssertionError.class)
    public void testAssertContainsIgnoreCaseWrongOrder() {
        // Tokens are present but in wrong order
        TestUtil.assertContainsIgnoreCase(SAMPLE_TEXT, "dog", "quick");
    }

    /*----------------------------------------------------------------------
     * Tests for checkContainsIgnoreCase
     *----------------------------------------------------------------------*/

    @Test
    public void testCheckContainsIgnoreCaseTrue() {
        assertTrue(TestUtil.checkContainsIgnoreCase(SAMPLE_TEXT,
                "the", "QUICK", "brown", "FOX"));
    }

    @Test
    public void testCheckContainsIgnoreCaseTrueWhenEmptyContains() {
        assertTrue(TestUtil.checkContainsIgnoreCase(SAMPLE_TEXT));
    }

    @Test
    public void testCheckContainsIgnoreCaseFalseMissingToken() {
        assertFalse(TestUtil.checkContainsIgnoreCase(SAMPLE_TEXT,
                "quick", "cat"));
    }

    @Test
    public void testCheckContainsIgnoreCaseFalseWrongOrder() {
        // Both tokens exist but order is reversed
        assertFalse(TestUtil.checkContainsIgnoreCase(SAMPLE_TEXT,
                "dog", "quick"));
    }

    /*----------------------------------------------------------------------
     * Tests for fetchResource
     *----------------------------------------------------------------------*/

    @Test
    public void testFetchResourceNotFoundThrowsRuntimeException() {
        String nonExistent = "this_resource_does_not_exist.txt";
        try {
            TestUtil.fetchResource(nonExistent);
            fail("Expected RuntimeException because resource does not exist");
        } catch (RuntimeException ex) {
            // The cause should be a NullPointerException (url is null) or
            // some other exception wrapped by RuntimeException.
            assertNotNull("Cause of RuntimeException should not be null", ex.getCause());
        }
    }

    /*----------------------------------------------------------------------
     * Tests for isReleaseMode
     *----------------------------------------------------------------------*/

    private String originalProperty;

    @Before
    public void captureOriginalProperty() {
        originalProperty = System.getProperty("performRelease");
    }

    @After
    public void restoreOriginalProperty() {
        if (originalProperty != null) {
            System.setProperty("performRelease", originalProperty);
        } else {
            System.clearProperty("performRelease");
        }
    }

    @Test
    public void testIsReleaseModeDefaultFalse() {
        System.clearProperty("performRelease");
        assertFalse(TestUtil.isReleaseMode());
    }

    @Test
    public void testIsReleaseModeTrueWhenPropertySet() {
        System.setProperty("performRelease", "true");
        assertTrue(TestUtil.isReleaseMode());
    }

    @Test
    public void testIsReleaseModeFalseWhenPropertySetToFalse() {
        System.setProperty("performRelease", "false");
        assertFalse(TestUtil.isReleaseMode());
    }

    @Test
    public void testIsReleaseModeIgnoresCaseAndInvalidValues() {
        System.setProperty("performRelease", "TrUe");
        assertTrue(TestUtil.isReleaseMode());

        System.setProperty("performRelease", "notABoolean");
        assertFalse(TestUtil.isReleaseMode());
    }
}
