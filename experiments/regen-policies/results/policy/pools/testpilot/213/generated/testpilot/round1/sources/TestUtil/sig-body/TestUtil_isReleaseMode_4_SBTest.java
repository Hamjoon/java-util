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
        // Preserve any existing value so we don't affect other tests
        String original = System.getProperty("performRelease");
        try {
            // Explicitly enable release mode
            System.setProperty("performRelease", "true");
            assertTrue("Release mode should be true when property is 'true'", TestUtil.isReleaseMode());

            // Explicitly disable release mode
            System.setProperty("performRelease", "false");
            assertFalse("Release mode should be false when property is 'false'", TestUtil.isReleaseMode());

            // Remove the property – default should be false
            System.clearProperty("performRelease");
            assertFalse("Release mode should default to false when property is absent", TestUtil.isReleaseMode());
        } finally {
            // Restore original state
            if (original != null) {
                System.setProperty("performRelease", original);
            } else {
                System.clearProperty("performRelease");
            }
        }
    }
}
