package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_hasAvailableMemory_9_SDTest {

    @Test
    public void testHasAvailableMemory() {
        // Zero bytes required should always be available.
        assertTrue("Zero bytes should be reported as available", 
                   SystemUtilities.hasAvailableMemory(0L));

        // An absurdly large request should never be satisfied on any realistic JVM.
        // Using Long.MAX_VALUE guarantees the request exceeds any possible heap size.
        assertFalse("Long.MAX_VALUE bytes should not be reported as available", 
                    SystemUtilities.hasAvailableMemory(Long.MAX_VALUE));
    }
}
