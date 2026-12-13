package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_hasAvailableMemory_10_SDTest {

    @Test
    public void testHasAvailableMemory() {
        // A request of 0 bytes should always be satisfied.
        assertTrue("Zero bytes should be reported as available", SystemUtilities.hasAvailableMemory(0));

        // A request of a single byte should be satisfied on any JVM that has started.
        assertTrue("One byte should be reported as available", SystemUtilities.hasAvailableMemory(1));

        // A request that exceeds the JVM's maximum memory should be reported as unavailable.
        long maxMemory = Runtime.getRuntime().maxMemory();
        assertFalse("Request larger than max memory should be reported as unavailable",
                SystemUtilities.hasAvailableMemory(maxMemory + 1));

        // A negative request is nonsensical but the implementation treats it as available.
        assertTrue("Negative required bytes should be reported as available", SystemUtilities.hasAvailableMemory(-123L));
    }
}
