package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SystemUtilities_getSystemLoadAverage_4_STest {

    @Test
    public void testGetSystemLoadAverage() {
        // Act: retrieve the system load average using the utility method.
        double load = SystemUtilities.getSystemLoadAverage();

        // Assert: the value should be either -1.0 (meaning not available) or a non‑negative number.
        // The JDK spec for OperatingSystemMXBean#getSystemLoadAverage states:
        //   Returns the system load average for the last minute; or a negative value if not available.
        assertThat("System load average should be -1.0 when unavailable or >= 0.0 otherwise",
                load, anyOf(equalTo(-1.0), greaterThanOrEqualTo(0.0)));
    }
}
