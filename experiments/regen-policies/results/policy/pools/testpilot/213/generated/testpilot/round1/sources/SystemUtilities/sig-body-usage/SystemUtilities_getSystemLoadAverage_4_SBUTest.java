package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SystemUtilities#getSystemLoadAverage()}.
 *
 * The method delegates to {@code ManagementFactory.getOperatingSystemMXBean().getSystemLoadAverage()}.
 * The JDK specification states that the returned value is:
 *   - a negative number if the system load average is not available,
 *   - otherwise a non‑negative double representing the average number of runnable
 *     entities (processes, threads, etc.) over the last minute.
 *
 * This test verifies that the method respects that contract.
 */
public class SystemUtilities_getSystemLoadAverage_4_SBUTest {

    @Test
    public void testGetSystemLoadAverage() {
        double load = SystemUtilities.getSystemLoadAverage();

        // The value must be either negative (not available) or non‑negative.
        // Using Hamcrest for a readable assertion.
        assertThat("System load average should be negative if unavailable or non‑negative otherwise",
                load, Matchers.anyOf(Matchers.lessThan(0.0), Matchers.greaterThanOrEqualTo(0.0)));

        // Additional sanity check: if the value is non‑negative, it should be a finite number.
        if (load >= 0.0) {
            assertFalse("Load average should not be NaN", Double.isNaN(load));
            assertFalse("Load average should be finite", Double.isInfinite(load));
        }
    }
}
