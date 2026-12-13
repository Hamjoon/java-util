package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;

/**
 * Tests for {@link SystemUtilities#getSystemLoadAverage()}.
 */
public class SystemUtilities_getSystemLoadAverage_4_SUTest {

    @Test
    public void testGetSystemLoadAverage() {
        // Obtain the expected value directly from the JDK MXBean.
        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
        double expected = osBean.getSystemLoadAverage();

        // Call the method under test.
        double actual = SystemUtilities.getSystemLoadAverage();

        // The contract of OperatingSystemMXBean#getSystemLoadAverage() is:
        //   * a non‑negative value representing the system load average, or
        //   * a negative value (commonly -1) if the load average is not available.
        if (expected >= 0) {
            // When a load average is available we expect the same (within a small tolerance).
            assertThat("System load average should be non‑negative", actual, Matchers.greaterThanOrEqualTo(0.0));
            assertEquals("System load average should match the MXBean value", expected, actual, 0.001);
        } else {
            // When not available the API specifies -1.0; SystemUtilities should propagate that.
            assertEquals("System load average should be -1.0 when unavailable", -1.0, actual, 0.0);
        }
    }
}
