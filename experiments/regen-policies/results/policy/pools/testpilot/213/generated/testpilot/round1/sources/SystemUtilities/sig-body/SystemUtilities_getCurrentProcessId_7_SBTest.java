package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;

public class SystemUtilities_getCurrentProcessId_7_SBTest {

    @Test
    public void testGetCurrentProcessId() {
        // Obtain the JVM name directly to compute the expected PID using the same algorithm
        RuntimeMXBean mxBean = ManagementFactory.getRuntimeMXBean();
        String jvmName = mxBean.getName(); // typical format: "<pid>@<hostname>"
        long expectedPid = 0L;
        int atIndex = jvmName.indexOf('@');
        if (atIndex > 0) {
            try {
                expectedPid = Long.parseLong(jvmName.substring(0, atIndex));
            } catch (NumberFormatException ignored) {
                // expectedPid stays 0
            }
        }

        // Call the method under test
        long actualPid = SystemUtilities.getCurrentProcessId();

        // Verify that the method returns the same value we derived manually
        assertEquals("Process ID should match the parsed value from RuntimeMXBean name", expectedPid, actualPid);
    }
}
