package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.management.ManagementFactory;

/**
 * Tests for {@link SystemUtilities#getCurrentProcessId()}.
 */
public class SystemUtilities_getCurrentProcessId_7_SDTest {

    @Test
    public void testGetCurrentProcessId() {
        // First call – obtain the PID
        long pid1 = SystemUtilities.getCurrentProcessId();

        // The PID should be a positive number
        assertThat("Process ID should be greater than zero", pid1, Matchers.greaterThan(0L));

        // Subsequent calls should return the same value
        long pid2 = SystemUtilities.getCurrentProcessId();
        assertEquals("Process ID should be consistent across calls", pid1, pid2);

        // Cross‑check with the JVM's ManagementFactory name, if it can be parsed
        String runtimeName = ManagementFactory.getRuntimeMXBean().getName(); // format: "<pid>@<hostname>"
        try {
            long expected = Long.parseLong(runtimeName.split("@")[0]);
            assertEquals("Process ID should match ManagementFactory PID", expected, pid1);
        } catch (NumberFormatException e) {
            // If the runtime name cannot be parsed, we already verified pid > 0
            assertTrue("PID should still be positive when runtime name cannot be parsed", pid1 > 0);
        }
    }
}
