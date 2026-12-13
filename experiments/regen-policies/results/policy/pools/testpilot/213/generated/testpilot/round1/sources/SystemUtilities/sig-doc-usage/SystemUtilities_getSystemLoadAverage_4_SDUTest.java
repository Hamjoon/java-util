package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_getSystemLoadAverage_4_SDUTest {

    @Test
    public void testGetSystemLoadAverage() {
        // Act: retrieve the system load average
        double load = SystemUtilities.getSystemLoadAverage();

        // Assert: the method contract states that it returns a non‑negative value
        // or -1.0 when the information is not available.
        // Therefore the result must be >= -1.0 and, if not -1.0, it must be >= 0.0.
        assertTrue("Load average should be >= -1.0", load >= -1.0);
        if (load != -1.0) {
            assertTrue("When available, load average should be non‑negative", load >= 0.0);
        }
    }
}
