package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import java.util.Map;
import java.lang.reflect.Field;
import java.util.TimeZone;
import static org.junit.Assert.*;

public class SystemUtilities_getSystemTimeZone_9_SBUTest {

    @Test
    public void testGetSystemTimeZone() throws Exception {
        // Preserve original environment state
        Map<String, String> env = System.getenv();
        Class<?> envClass = env.getClass();
        Field mField = envClass.getDeclaredField("m");
        mField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> mutableEnv = (Map<String, String>) mField.get(env);
        String originalTz = mutableEnv.get("TZ");

        try {
            // ---- Scenario 1: TZ environment variable is set ----
            mutableEnv.put("TZ", "UTC");
            TimeZone tzFromEnv = SystemUtilities.getSystemTimeZone();
            assertNotNull("TimeZone should never be null", tzFromEnv);
            assertEquals("When TZ=UTC the returned TimeZone ID should be UTC",
                    TimeZone.getTimeZone("UTC").getID(),
                    tzFromEnv.getID());

            // ---- Scenario 2: TZ environment variable is removed ----
            mutableEnv.remove("TZ");
            TimeZone tzDefault = SystemUtilities.getSystemTimeZone();
            assertNotNull("TimeZone should never be null", tzDefault);
            assertEquals("When TZ is not set the method should return the default TimeZone",
                    TimeZone.getDefault().getID(),
                    tzDefault.getID());

        } finally {
            // Restore original environment
            if (originalTz != null) {
                mutableEnv.put("TZ", originalTz);
            } else {
                mutableEnv.remove("TZ");
            }
        }
    }
}
