package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.management.ManagementFactory;

/**
 * Tests for {@link SystemUtilities#getCurrentProcessId()}.
 */
public class SystemUtilities_getCurrentProcessId_7_SUTest {

    @Test
    public void testGetCurrentProcessId() {
        // Act
        long pid = SystemUtilities.getCurrentProcessId();

        // Assert that a PID was returned and it is a positive number.
        assertTrue("Process ID should be greater than zero", pid > 0);

        // Try to obtain the same PID via the standard JDK MXBean.
        String runtimeName = ManagementFactory.getRuntimeMXBean().getName(); // format: "<pid>@<hostname>"
        long expectedPid = -1;
        try {
            expectedPid = Long.parseLong(runtimeName.split("@")[0]);
        } catch (Exception ignored) {
            // If parsing fails we fall back to only the positivity check above.
        }

        // If we could parse a valid PID, verify that both sources agree.
        if (expectedPid > 0) {
            assertEquals("PID from SystemUtilities should match MXBean PID", expectedPid, pid);
        }
    }
}
