package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getSystemLoadAverage_4_SBTest {

    @Test
    public void testGetSystemLoadAverage() {
        // Act: invoke the method under test
        double load = SystemUtilities.getSystemLoadAverage();

        // Assert: the returned value must be a valid load average.
        // According to the Javadoc of OperatingSystemMXBean#getSystemLoadAverage(),
        // the method returns a negative value (typically -1) if the load average is not available.
        // Therefore the result should never be less than -1.0.
        assertTrue("System load average should be >= -1.0, but was " + load, load >= -1.0);
        // Additionally, the value should not be NaN.
        assertFalse("System load average should not be NaN", Double.isNaN(load));
    }
}
