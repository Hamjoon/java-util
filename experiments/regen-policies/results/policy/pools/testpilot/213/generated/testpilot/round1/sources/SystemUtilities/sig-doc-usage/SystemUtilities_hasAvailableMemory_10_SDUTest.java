package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_hasAvailableMemory_10_SDUTest {

    @Test
    public void testHasAvailableMemory() {
        // Zero bytes should always be reported as available.
        assertTrue("Zero bytes should be reported as available", SystemUtilities.hasAvailableMemory(0L));

        // One byte should also be available on any realistic JVM.
        assertTrue("One byte should be reported as available", SystemUtilities.hasAvailableMemory(1L));

        // A ridiculously large request (greater than any possible heap) must be reported as unavailable.
        assertFalse("Long.MAX_VALUE bytes should not be reported as available",
                SystemUtilities.hasAvailableMemory(Long.MAX_VALUE));
    }
}
