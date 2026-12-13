package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_hasAvailableMemory_10_SBDUTest {

    @Test
    public void testHasAvailableMemory() {
        // Obtain the current free memory reported by SystemUtilities
        long freeMemory = SystemUtilities.getMemoryInfo().getFreeMemory();

        // 1. Zero bytes required – should always be true
        assertTrue("Zero bytes should always be reported as available",
                SystemUtilities.hasAvailableMemory(0L));

        // 2. Negative bytes required – also should be true (free memory is >= any negative number)
        assertTrue("Negative required bytes should be reported as available",
                SystemUtilities.hasAvailableMemory(-1L));

        // 3. Exactly the amount of free memory – should be true
        assertTrue("Exact free memory should be reported as available",
                SystemUtilities.hasAvailableMemory(freeMemory));

        // 4. One byte more than free memory – should be false (unless we are at Long.MAX_VALUE, which is practically impossible)
        if (freeMemory != Long.MAX_VALUE) {
            long tooMuch = freeMemory + 1;
            assertFalse("More than free memory should be reported as unavailable",
                    SystemUtilities.hasAvailableMemory(tooMuch));
        }
    }
}
