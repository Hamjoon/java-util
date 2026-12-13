package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SystemUtilities#getSystemLoadAverage()}.
 */
public class SystemUtilities_getSystemLoadAverage_4_SUTest {

    @Test
    public void testGetSystemLoadAverage() {
        // Act: obtain the system load average
        double load = SystemUtilities.getSystemLoadAverage();

        // Assert: the value must be either a non‑negative number (valid load average)
        // or exactly -1.0 which indicates that the load average is not available on the platform.
        assertThat("System load average should be >= 0.0 or -1.0 when unavailable",
                load, Matchers.anyOf(
                        Matchers.greaterThanOrEqualTo(0.0),
                        Matchers.is(-1.0)
                ));

        // Additionally, ensure the method never returns NaN.
        assertFalse("System load average must not be NaN", Double.isNaN(load));
    }
}
