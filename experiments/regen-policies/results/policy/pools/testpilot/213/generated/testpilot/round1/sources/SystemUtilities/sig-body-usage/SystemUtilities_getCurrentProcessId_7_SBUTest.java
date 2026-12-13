package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.management.ManagementFactory;

/**
 * Tests for {@link SystemUtilities#getCurrentProcessId()}.
 */
public class SystemUtilities_getCurrentProcessId_7_SBUTest {

    @Test
    public void testGetCurrentProcessId() {
        // Act: obtain the PID via the method under test
        long actualPid = SystemUtilities.getCurrentProcessId();

        // Compute the expected PID using the same logic the implementation uses
        String jvmName = ManagementFactory.getRuntimeMXBean().getName(); // e.g. "12345@hostname"
        int atPos = jvmName.indexOf('@');
        long expectedPid = 0L;
        if (atPos > 0) {
            try {
                expectedPid = Long.parseLong(jvmName.substring(0, atPos));
            } catch (NumberFormatException ignored) {
                // expectedPid stays 0
            }
        }

        // Verify that the two values match and that a realistic PID is returned
        assertEquals("The PID returned by SystemUtilities does not match the JVM's PID", expectedPid, actualPid);
        assertTrue("The PID should be a positive number", actualPid > 0);
    }
}
