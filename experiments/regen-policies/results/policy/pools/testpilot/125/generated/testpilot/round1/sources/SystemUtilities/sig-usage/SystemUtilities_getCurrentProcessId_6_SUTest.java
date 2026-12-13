package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.management.ManagementFactory;

/**
 * Tests for {@link SystemUtilities#getCurrentProcessId()}.
 */
public class SystemUtilities_getCurrentProcessId_6_SUTest {

    @Test
    public void testGetCurrentProcessId() {
        // Act: obtain the PID from the utility method
        long pid = SystemUtilities.getCurrentProcessId();

        // Assert: the PID should be a positive number
        assertTrue("PID should be greater than zero", pid > 0);

        // Optional cross‑check with the MXBean (format is usually \"pid@host\")
        String runtimeName = ManagementFactory.getRuntimeMXBean().getName();
        long expectedPid = -1;
        try {
            expectedPid = Long.parseLong(runtimeName.split("@")[0]);
        } catch (Exception ignored) {
            // If parsing fails we simply skip the cross‑check; the primary
            // assertion above already guarantees a sensible value.
        }

        if (expectedPid > 0) {
            assertEquals("PID reported by SystemUtilities should match MXBean PID",
                         expectedPid, pid);
        }

        // Verify that repeated calls return the same value (process ID is immutable)
        assertEquals("Repeated calls should return the same PID",
                     pid, SystemUtilities.getCurrentProcessId());
    }
}
