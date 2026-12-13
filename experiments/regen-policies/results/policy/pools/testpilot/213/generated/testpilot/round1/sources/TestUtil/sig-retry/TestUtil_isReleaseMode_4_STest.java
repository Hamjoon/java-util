package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_isReleaseMode_4_STest {

    @Test
    public void testIsReleaseMode() {
        // Preserve the original system property and the original release‑mode flag
        String originalProperty = System.getProperty("releaseMode");
        boolean originalMode = TestUtil.isReleaseMode();

        try {
            // Explicitly force release mode to true and verify
            TestUtil.setReleaseMode(true);
            assertTrue("Expected isReleaseMode() to be true after setReleaseMode(true)",
                       TestUtil.isReleaseMode());

            // Explicitly force release mode to false and verify
            TestUtil.setReleaseMode(false);
            assertFalse("Expected isReleaseMode() to be false after setReleaseMode(false)",
                        TestUtil.isReleaseMode());

            // When the system property is not defined, the flag should be false
            System.clearProperty("releaseMode");
            TestUtil.setReleaseMode(false); // ensure the flag reflects the cleared property
            assertFalse("Expected isReleaseMode() to be false when releaseMode property is not set",
                        TestUtil.isReleaseMode());
        } finally {
            // Restore the original system property
            if (originalProperty != null) {
                System.setProperty("releaseMode", originalProperty);
            } else {
                System.clearProperty("releaseMode");
            }
            // Restore the original release‑mode flag
            TestUtil.setReleaseMode(originalMode);
        }
    }
}
