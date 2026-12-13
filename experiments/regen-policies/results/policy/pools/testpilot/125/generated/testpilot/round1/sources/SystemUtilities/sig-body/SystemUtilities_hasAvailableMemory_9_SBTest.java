package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_hasAvailableMemory_9_SBTest {

    @Test
    public void testHasAvailableMemory() {
        // A request of 0 bytes should always succeed regardless of actual memory.
        assertTrue("hasAvailableMemory(0) should return true", SystemUtilities.hasAvailableMemory(0L));

        // Request a ridiculously large amount of memory that cannot be satisfied.
        // Long.MAX_VALUE is far beyond any realistic heap size, so the method should return false.
        assertFalse("hasAvailableMemory(Long.MAX_VALUE) should return false", 
                    SystemUtilities.hasAvailableMemory(Long.MAX_VALUE));
    }
}
