package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class TestUtil_isReleaseMode_4_SBTest {

    @Test
    public void testIsReleaseMode() {
        // Preserve any existing value so we can restore it after the test
        String original = System.getProperty("performRelease");

        try {
            // Case 1: property not set (should default to false)
            System.clearProperty("performRelease");
            assertFalse("When property is absent, isReleaseMode() should be false", TestUtil.isReleaseMode());

            // Case 2: property set to "true" (case‑insensitive)
            System.setProperty("performRelease", "true");
            assertTrue("When property is \"true\", isReleaseMode() should be true", TestUtil.isReleaseMode());

            // Case 3: property set to "TRUE" (uppercase)
            System.setProperty("performRelease", "TRUE");
            assertTrue("When property is \"TRUE\", isReleaseMode() should be true", TestUtil.isReleaseMode());

            // Case 4: property set to an invalid value (should be false)
            System.setProperty("performRelease", "invalid");
            assertFalse("When property is not a boolean string, isReleaseMode() should be false", TestUtil.isReleaseMode());

            // Case 5: property set to "false"
            System.setProperty("performRelease", "false");
            assertFalse("When property is \"false\", isReleaseMode() should be false", TestUtil.isReleaseMode());
        } finally {
            // Restore original property value
            if (original != null) {
                System.setProperty("performRelease", original);
            } else {
                System.clearProperty("performRelease");
            }
        }
    }
}
