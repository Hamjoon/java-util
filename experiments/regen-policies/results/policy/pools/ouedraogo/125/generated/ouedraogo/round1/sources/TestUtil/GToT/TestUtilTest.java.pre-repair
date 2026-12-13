package com.cedarsoftware.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.Assert.*;

public class TestUtilTest {

    /*--------------------------------------------------------------------
     *  Helper methods for restoring system properties after each test
     *--------------------------------------------------------------------*/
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

    /*====================================================================
     *  Tests for assertContainsIgnoreCase
     *====================================================================*/

    @Test
    public void testAssertContainsIgnoreCase_SuccessSimple() {
        // simple positive case – the tokens appear in order, same case
        TestUtil.assertContainsIgnoreCase("Hello World", "Hello", "World");
    }

    @Test
    public void testAssertContainsIgnoreCase_SuccessCaseInsensitive() {
        // tokens appear with different case – should still pass
        TestUtil.assertContainsIgnoreCase("The QUICK brown FOX", "quick", "FoX");
    }

    @Test
    public void testAssertContainsIgnoreCase_SuccessWithExtraText() {
        // source contains a lot of extra text; only order matters
        String source = "Start middle END";
        TestUtil.assertContainsIgnoreCase(source, "start", "end");
    }

    // NOTE: The method uses Java's `assert` statement.  When assertions are disabled the
    // method becomes a no‑op for failing cases.  Therefore we only test the *positive*
    // path (which works regardless of the `-ea` flag).

    /*====================================================================
     *  Tests for checkContainsIgnoreCase
     *====================================================================*/

    @Test
    public void testCheckContainsIgnoreCase_AllPresent() {
        assertTrue(TestUtil.checkContainsIgnoreCase("Alpha Beta Gamma", "alpha", "GAMMA"));
    }

    @Test
    public void testCheckContainsIgnoreCase_MissingToken() {
        assertFalse(TestUtil.checkContainsIgnoreCase("Alpha Beta Gamma", "alpha", "delta"));
    }

    @Test
    public void testCheckContainsIgnoreCase_WrongOrder() {
        // tokens are present but out of order – should return false
        assertFalse(TestUtil.checkContainsIgnoreCase("first second third", "third", "first"));
    }

    @Test
    public void testCheckContainsIgnoreCase_EmptyContainsArray() {
        // No tokens to check – by definition the condition is satisfied
        assertTrue(TestUtil.checkContainsIgnoreCase("anything", new String[0]));
    }

    @Test(expected = NullPointerException.class)
    public void testCheckContainsIgnoreCase_NullSource() {
        // source is null → NPE when calling toLowerCase()
        TestUtil.checkContainsIgnoreCase(null, "anything");
    }

    @Test
    public void testCheckContainsIgnoreCase_NullToken() {
        // A null token in the var‑args array causes a NPE inside indexOf()
        try {
            TestUtil.checkContainsIgnoreCase("some text", (String) null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    /*====================================================================
     *  Tests for fetchResource
     *====================================================================*/

    @Test
    public void testFetchResource_ExistingResource() throws Exception {
        // We use the compiled class file of this test itself as a known resource.
        // The resource is binary, but we can still verify that the returned string is non‑empty.
        String resourceName = "TestUtilTest.class";
        String content = TestUtil.fetchResource(resourceName);
        assertNotNull(content);
        assertFalse(content.isEmpty());

        // The class file should contain the string "public class TestUtilTest"
        // (as plain text when interpreted as UTF‑8).  This is a reasonable sanity check.
        assertTrue(content.contains("TestUtilTest"));
    }

    @Test
    public void testFetchResource_NonExistingResource() {
        String missing = "this_resource_does_not_exist_12345.txt";
        try {
            TestUtil.fetchResource(missing);
            fail("Expected RuntimeException because resource does not exist");
        } catch (RuntimeException e) {
            // The cause is typically a NullPointerException from getResource returning null
            assertNotNull(e.getCause());
        }
    }

    @Test
    public void testFetchResource_NullName() {
        try {
            TestUtil.fetchResource(null);
            fail("Expected RuntimeException because name is null");
        } catch (RuntimeException e) {
            // The underlying cause is a NullPointerException from getResource(null)
            assertNotNull(e.getCause());
        }
    }

    /*====================================================================
     *  Tests for isReleaseMode
     *====================================================================*/

    @Test
    public void testIsReleaseMode_DefaultIsFalse() {
        // Ensure the system property is not set – the method should return false
        System.clearProperty("performRelease");
        assertFalse(TestUtil.isReleaseMode());
    }

    @Test
    public void testIsReleaseMode_TrueWhenPropertySet() {
        System.setProperty("performRelease", "true");
        assertTrue(TestUtil.isReleaseMode());
    }

    @Test
    public void testIsReleaseMode_FalseWhenPropertySetToFalse() {
        System.setProperty("performRelease", "false");
        assertFalse(TestUtil.isReleaseMode());
    }

    @Test
    public void testIsReleaseMode_HandlesInvalidBoolean() {
        System.setProperty("performRelease", "notABoolean");
        // Boolean.parseBoolean returns false for any value other than "true" (ignoring case)
        assertFalse(TestUtil.isReleaseMode());
    }
}
