package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_hasAvailableMemory_10_SUTest {

    @Test
    public void testHasAvailableMemory() {
        // A request of 0 bytes should always be satisfied.
        assertTrue("hasAvailableMemory(0) should be true on any JVM", 
                   SystemUtilities.hasAvailableMemory(0L));

        // A request that exceeds any realistic amount of memory should be denied.
        // Long.MAX_VALUE is far larger than any possible heap size.
        assertFalse("hasAvailableMemory(Long.MAX_VALUE) should be false on any JVM", 
                    SystemUtilities.hasAvailableMemory(Long.MAX_VALUE));
    }
}
