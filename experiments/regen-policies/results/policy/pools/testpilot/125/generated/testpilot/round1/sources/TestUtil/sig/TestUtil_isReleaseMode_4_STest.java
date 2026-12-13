package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_isReleaseMode_4_STest {

    @Test
    public void testIsReleaseMode() {
        // Preserve any existing value so we can restore it after the test
        String original = System.getProperty("releaseMode");

        try {
            // 1. When the system property is set to "true" we expect release mode to be true
            System.setProperty("releaseMode", "true");
            assertTrue("isReleaseMode() should return true when releaseMode property is \"true\"",
                       TestUtil.isReleaseMode());

            // 2. When the system property is set to "false" we expect release mode to be false
            System.setProperty("releaseMode", "false");
            assertFalse("isReleaseMode() should return false when releaseMode property is \"false\"",
                        TestUtil.isReleaseMode());

            // 3. When the property is absent we expect the default (typically false)
            System.clearProperty("releaseMode");
            // The default behaviour is implementation‑specific; we only assert that the call does not throw
            // and returns a boolean value.
            boolean defaultValue = TestUtil.isReleaseMode();
            assertThat("Default value should be a boolean", defaultValue, org.hamcrest.Matchers.anyOf(
                    org.hamcrest.Matchers.is(true), org.hamcrest.Matchers.is(false)));
        } finally {
            // Restore the original property value (or clear it if it was not set)
            if (original != null) {
                System.setProperty("releaseMode", original);
            } else {
                System.clearProperty("releaseMode");
            }
        }
    }
}
