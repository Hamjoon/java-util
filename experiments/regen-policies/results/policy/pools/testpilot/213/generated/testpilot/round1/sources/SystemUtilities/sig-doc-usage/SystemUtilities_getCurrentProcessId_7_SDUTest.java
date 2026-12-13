package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.management.ManagementFactory;

/**
 * Tests for {@link SystemUtilities#getCurrentProcessId()}.
 */
public class SystemUtilities_getCurrentProcessId_7_SDUTest {

    @Test
    public void testGetCurrentProcessId() {
        // Obtain the PID via the method under test
        long pid = SystemUtilities.getCurrentProcessId();

        // The PID should be a positive number
        assertTrue("PID should be greater than zero", pid > 0);

        // Verify that the PID matches the one reported by the JDK's ManagementFactory
        String runtimeName = ManagementFactory.getRuntimeMXBean().getName(); // format: "<pid>@<hostname>"
        long expectedPid = parsePid(runtimeName);
        assertEquals("PID reported by SystemUtilities should match ManagementFactory", expectedPid, pid);

        // Re‑invoke to ensure the value is stable across calls
        long pidAgain = SystemUtilities.getCurrentProcessId();
        assertEquals("Subsequent calls should return the same PID", pid, pidAgain);
    }

    /**
     * Extracts the numeric PID from a RuntimeMXBean name string.
     * The typical format is "<pid>@<hostname>".
     *
     * @param runtimeName the string returned by RuntimeMXBean.getName()
     * @return the parsed PID, or -1 if parsing fails
     */
    private static long parsePid(String runtimeName) {
        if (runtimeName == null) {
            return -1;
        }
        int atIndex = runtimeName.indexOf('@');
        String pidPart = (atIndex > 0) ? runtimeName.substring(0, atIndex) : runtimeName;
        try {
            return Long.parseLong(pidPart);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
