package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;

/**
 * Tests for {@link SystemUtilities#getCurrentProcessId()}.
 */
public class SystemUtilities_getCurrentProcessId_6_SDUTest {

    @Test
    public void testGetCurrentProcessId() {
        // Obtain the PID via the utility method.
        long pidFromUtility = SystemUtilities.getCurrentProcessId();

        // The PID should be a positive number.
        assertTrue("PID should be greater than zero", pidFromUtility > 0);

        // Cross‑check with the JVM's MXBean name (format: "<pid>@<hostname>").
        RuntimeMXBean runtimeMxBean = ManagementFactory.getRuntimeMXBean();
        String name = runtimeMxBean.getName(); // e.g., "12345@myhost"
        long pidFromMxBean = parsePidFromMxBeanName(name);

        // The two values should match (or at least be consistent on the same JVM).
        assertEquals("PID from SystemUtilities should match MXBean PID", pidFromMxBean, pidFromUtility);
    }

    /**
     * Parses the PID from the MXBean name string.
     *
     * @param mxBeanName the string returned by RuntimeMXBean.getName()
     * @return the PID part as a long
     */
    private static long parsePidFromMxBeanName(String mxBeanName) {
        // The name is typically "<pid>@<hostname>"
        int atIndex = mxBeanName.indexOf('@');
        String pidPart = (atIndex > 0) ? mxBeanName.substring(0, atIndex) : mxBeanName;
        try {
            return Long.parseLong(pidPart);
        } catch (NumberFormatException e) {
            // If parsing fails, fall back to -1 to make the test fail clearly.
            fail("Unable to parse PID from RuntimeMXBean name: " + mxBeanName);
            return -1; // unreachable
        }
    }
}
