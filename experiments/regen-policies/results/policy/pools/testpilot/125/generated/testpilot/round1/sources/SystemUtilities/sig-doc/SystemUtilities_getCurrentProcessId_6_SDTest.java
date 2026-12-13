package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.management.ManagementFactory;

/**
 * Tests for {@link SystemUtilities#getCurrentProcessId()}.
 */
public class SystemUtilities_getCurrentProcessId_6_SDTest {

    @Test
    public void testGetCurrentProcessId() {
        // Obtain the PID via the method under test
        long pid = SystemUtilities.getCurrentProcessId();

        // The PID should be a positive number
        assertTrue("Process ID should be greater than zero", pid > 0);

        // Cross‑check with the PID reported by the RuntimeMXBean (format: pid@hostname)
        String runtimeName = ManagementFactory.getRuntimeMXBean().getName();
        String[] parts = runtimeName.split("@");
        assertTrue("RuntimeMXBean name should contain '@'", parts.length == 2);
        long expectedPid;
        try {
            expectedPid = Long.parseLong(parts[0]);
        } catch (NumberFormatException e) {
            // If parsing fails, we cannot perform the cross‑check; just ensure the method returned a positive value
            return;
        }

        // The two PIDs should match
        assertEquals("PID from SystemUtilities should match RuntimeMXBean PID", expectedPid, pid);
    }
}
