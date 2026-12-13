package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_hasAvailableMemory_10_SBUTest {

    @Test
    public void testHasAvailableMemory() {
        // Requesting 0 bytes should always succeed.
        assertTrue("Zero bytes should be reported as available", 
                   SystemUtilities.hasAvailableMemory(0L));

        // Requesting an absurdly large amount of memory should always fail.
        assertFalse("Long.MAX_VALUE bytes should never be reported as available", 
                    SystemUtilities.hasAvailableMemory(Long.MAX_VALUE));
    }
}
