package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.management.ManagementFactory;

/**
 * Tests for {@link SystemUtilities#getCurrentProcessId()}.
 */
public class SystemUtilities_getCurrentProcessId_7_SBDUTest {

    @Test
    public void testGetCurrentProcessId() {
        // Compute the expected PID using the same algorithm that SystemUtilities uses.
        String jvmName = ManagementFactory.getRuntimeMXBean().getName(); // format: "<pid>@<hostname>"
        long expectedPid = 0L;
        int atPos = jvmName.indexOf('@');
        if (atPos > 0) {
            try {
                expectedPid = Long.parseLong(jvmName.substring(0, atPos));
            } catch (NumberFormatException ignored) {
                // expectedPid stays 0
            }
        }

        // Call the method under test.
        long actualPid = SystemUtilities.getCurrentProcessId();

        // Verify that the returned PID matches the expected value.
        assertEquals("The PID returned by SystemUtilities.getCurrentProcessId() should match the parsed JVM name.", expectedPid, actualPid);
    }
}
