package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.management.ManagementFactory;

/**
 * Tests for {@link SystemUtilities#getCurrentProcessId()}.
 */
public class SystemUtilities_getCurrentProcessId_7_SBDTest {

    @Test
    public void testGetCurrentProcessId() {
        // Call the method under test.
        long pid = SystemUtilities.getCurrentProcessId();

        // The PID should be non‑negative.
        assertTrue("PID should be non‑negative", pid >= 0);

        // Obtain the raw JVM name that the implementation parses.
        String jvmName = ManagementFactory.getRuntimeMXBean().getName();
        int atIndex = jvmName.indexOf('@');

        if (atIndex > 0) {
            // Normal case: the name contains a numeric PID before the '@'.
            try {
                long expectedPid = Long.parseLong(jvmName.substring(0, atIndex));
                assertEquals("PID should match the value parsed from RuntimeMXBean name", expectedPid, pid);
            } catch (NumberFormatException ignored) {
                // If the name is malformed, the implementation returns 0.
                assertEquals("When the JVM name cannot be parsed, PID should be 0", 0L, pid);
            }
        } else {
            // If the name does not contain '@', the implementation returns 0.
            assertEquals("When the JVM name lacks '@', PID should be 0", 0L, pid);
        }
    }
}
