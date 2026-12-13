package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SystemUtilities#getCurrentProcessId()}.
 */
public class SystemUtilities_getCurrentProcessId_7_STest {

    @Test
    public void testGetCurrentProcessId() {
        // First call – obtain the PID
        long pid1 = SystemUtilities.getCurrentProcessId();

        // The PID should be a non‑negative number (most OSes use positive PIDs,
        // but some implementations may return 0 for the current process).
        assertThat("Process ID should be non‑negative", pid1, Matchers.greaterThanOrEqualTo(0L));

        // Second call – should return the same value as the first call
        long pid2 = SystemUtilities.getCurrentProcessId();
        assertEquals("Subsequent calls should return the same PID", pid1, pid2);
    }
}
