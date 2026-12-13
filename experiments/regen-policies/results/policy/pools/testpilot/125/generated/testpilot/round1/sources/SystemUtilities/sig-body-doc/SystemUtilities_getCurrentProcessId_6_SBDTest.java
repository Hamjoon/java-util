package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getCurrentProcessId_6_SBDTest {

    @Test
    public void testGetCurrentProcessId() {
        // Obtain the JVM name directly from the RuntimeMXBean – this is the source
        // of truth for the implementation under test.
        String jvmName = java.lang.management.ManagementFactory.getRuntimeMXBean().getName();
        int atIndex = jvmName.indexOf('@');

        long expectedPid = 0L;
        if (atIndex > 0) {
            try {
                expectedPid = Long.parseLong(jvmName.substring(0, atIndex));
            } catch (NumberFormatException ignored) {
                // expectedPid stays 0
            }
        }

        long actualPid = SystemUtilities.getCurrentProcessId();

        // The method should return the same PID that we derived manually.
        assertEquals("The PID returned by SystemUtilities does not match the JVM name parsing.", expectedPid, actualPid);

        // Additionally, when the JVM name is well‑formed we expect a positive PID.
        if (expectedPid > 0) {
            assertTrue("PID should be positive for a well‑formed JVM name.", actualPid > 0);
        }
    }
}
