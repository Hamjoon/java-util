package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.management.ManagementFactory;

/**
 * Tests for {@link SystemUtilities#getCurrentProcessId()}.
 */
public class SystemUtilities_getCurrentProcessId_6_SBUTest {

    @Test
    public void testGetCurrentProcessId() {
        // Compute the expected PID using the same algorithm that SystemUtilities uses.
        String jvmName = ManagementFactory.getRuntimeMXBean().getName();
        int atIndex = jvmName.indexOf('@');
        long expectedPid;
        if (atIndex < 1) {
            expectedPid = 0L;
        } else {
            try {
                expectedPid = Long.parseLong(jvmName.substring(0, atIndex));
            } catch (NumberFormatException ignored) {
                expectedPid = 0L;
            }
        }

        // Invoke the method under test.
        long actualPid = SystemUtilities.getCurrentProcessId();

        // Verify that the returned PID matches the expected value.
        assertEquals("The PID returned by SystemUtilities does not match the expected value.", expectedPid, actualPid);
    }
}
