package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;

/**
 * Tests for {@link SystemUtilities#getSystemLoadAverage()}.
 */
public class SystemUtilities_getSystemLoadAverage_4_SBUTest {

    @Test
    public void testGetSystemLoadAverage() {
        // Obtain the expected value directly from the OperatingSystemMXBean.
        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
        double expected = osBean.getSystemLoadAverage();

        // Call the method under test.
        double actual = SystemUtilities.getSystemLoadAverage();

        // The contract of getSystemLoadAverage() is to return the same value as the MXBean.
        // It may be a non‑negative number or a negative value (typically -1) if the load
        // average is not available on the current platform.  We therefore compare the two
        // values exactly.
        assertEquals("System load average should match the OperatingSystemMXBean value",
                     expected, actual, 0.0);
    }
}
