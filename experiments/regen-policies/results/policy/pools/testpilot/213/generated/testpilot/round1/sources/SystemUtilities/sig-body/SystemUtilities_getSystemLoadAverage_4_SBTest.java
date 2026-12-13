package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getSystemLoadAverage_4_SBTest {

    @Test
    public void testGetSystemLoadAverage() {
        // Act: invoke the method under test
        double loadAverage = SystemUtilities.getSystemLoadAverage();

        // Assert: the returned value must be a valid double.
        // According to the Javadoc of OperatingSystemMXBean#getSystemLoadAverage(),
        // the method returns a non‑negative value representing the system load average,
        // or a negative value (typically -1) if the load average is not available.
        // Therefore the result should be >= -1.0 and must not be NaN.
        assertFalse("Load average should not be NaN", Double.isNaN(loadAverage));
        assertTrue("Load average should be >= -1.0", loadAverage >= -1.0);
    }
}
