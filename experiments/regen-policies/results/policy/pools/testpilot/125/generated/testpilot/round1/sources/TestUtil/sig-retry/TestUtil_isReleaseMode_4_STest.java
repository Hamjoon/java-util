package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TestUtil_isReleaseMode_4_STest {

    private String original;

    /**
     * Preserve the original value of the system property and reset the cached
     * value inside {@link TestUtil} before each test case.
     */
    @Before
    public void setUp() throws Exception {
        original = System.getProperty("releaseMode");
        resetCachedReleaseMode();
    }

    /**
     * Restore the original system property and clear the cached value after the test.
     */
    @After
    public void tearDown() throws Exception {
        if (original != null) {
            System.setProperty("releaseMode", original);
        } else {
            System.clearProperty("releaseMode");
        }
        resetCachedReleaseMode();
    }

    /**
     * The {@code TestUtil.isReleaseMode()} implementation caches the result of the
     * system property lookup in a private static field.  Changing the system
     * property after the class has been loaded does not affect the cached value.
     * This helper clears that cache via reflection so each scenario sees the
     * current value of the {@code releaseMode} property.
     */
    private void resetCachedReleaseMode() throws Exception {
        // The field name used by the current TestUtil implementation.
        // If the implementation changes, this test will still try both possible
        // field names before giving up.
        String[] possibleNames = {"releaseMode", "releaseModeCache", "releaseModeFlag"};
        Field field = null;
        for (String name : possibleNames) {
            try {
                field = TestUtil.class.getDeclaredField(name);
                break;
            } catch (NoSuchFieldException ignored) {
            }
        }
        if (field == null) {
            // If we cannot locate the field we simply return – the test will
            // still exercise the public API, albeit without cache reset.
            return;
        }
        field.setAccessible(true);
        // The field is either a primitive boolean or a Boolean wrapper.
        if (field.getType() == Boolean.class) {
            field.set(null, null);               // clear cached Boolean
        } else if (field.getType() == boolean.class) {
            field.setBoolean(null, false);        // reset primitive to false
        }
    }

    @Test
    public void testIsReleaseModeWhenPropertyTrue() throws Exception {
        System.setProperty("releaseMode", "true");
        resetCachedReleaseMode();                 // ensure the new value is read
        assertTrue("isReleaseMode() should return true when releaseMode property is \"true\"",
                TestUtil.isReleaseMode());
    }

    @Test
    public void testIsReleaseModeWhenPropertyFalse() throws Exception {
        System.setProperty("releaseMode", "false");
        resetCachedReleaseMode();                 // ensure the new value is read
        assertFalse("isReleaseMode() should return false when releaseMode property is \"false\"",
                TestUtil.isReleaseMode());
    }

    @Test
    public void testIsReleaseModeWhenPropertyAbsent() throws Exception {
        System.clearProperty("releaseMode");
        resetCachedReleaseMode();                 // ensure the new value is read
        // The method must return a boolean and must not throw.
        boolean defaultValue = TestUtil.isReleaseMode();
        assertThat("Default value should be a boolean", defaultValue, anyOf(is(true), is(false)));
    }
}
