package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_isReleaseMode_4_STest {

    @Test
    public void testIsReleaseMode() {
        // Preserve the original value so we can restore it after the test
        String original = System.getProperty("releaseMode");

        try {
            // When the system property is set to "true", isReleaseMode() should return true
            System.setProperty("releaseMode", "true");
            assertTrue("Expected isReleaseMode() to be true when releaseMode= true", TestUtil.isReleaseMode());

            // When the system property is set to any other value (including "false"), it should return false
            System.setProperty("releaseMode", "false");
            assertFalse("Expected isReleaseMode() to be false when releaseMode= false", TestUtil.isReleaseMode());

            // When the property is not defined at all, it should also return false
            System.clearProperty("releaseMode");
            assertFalse("Expected isReleaseMode() to be false when releaseMode is not set", TestUtil.isReleaseMode());
        } finally {
            // Restore the original system property value
            if (original != null) {
                System.setProperty("releaseMode", original);
            } else {
                System.clearProperty("releaseMode");
            }
        }
    }
}
