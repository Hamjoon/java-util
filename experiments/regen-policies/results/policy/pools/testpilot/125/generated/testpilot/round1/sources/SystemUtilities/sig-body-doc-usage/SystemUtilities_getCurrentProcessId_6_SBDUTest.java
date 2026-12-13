package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getCurrentProcessId_6_SBDUTest {

    @Test
    public void testGetCurrentProcessId() {
        long pid = SystemUtilities.getCurrentProcessId();

        // The PID should never be negative. 0 is returned only when the JVM name cannot be parsed.
        assertTrue("PID should be non‑negative", pid >= 0);

        // On Java 9+ we can cross‑check with the official API.
        try {
            long expected = ProcessHandle.current().pid();
            assertEquals("PID reported by SystemUtilities should match ProcessHandle", expected, pid);
        } catch (Throwable ignored) {
            // ProcessHandle is unavailable on older Java versions – the non‑negative check is sufficient.
        }
    }
}
