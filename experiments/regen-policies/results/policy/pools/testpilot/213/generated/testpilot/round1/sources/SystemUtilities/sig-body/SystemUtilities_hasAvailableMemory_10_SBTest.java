package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_hasAvailableMemory_10_SBTest {

    @Test
    public void testHasAvailableMemory() {
        // When required bytes is zero, the method should always return true
        assertTrue("hasAvailableMemory(0) should be true", SystemUtilities.hasAvailableMemory(0L));

        // When required bytes is larger than any realistic amount of free memory,
        // the method should return false. Using Long.MAX_VALUE guarantees this.
        assertFalse("hasAvailableMemory(Long.MAX_VALUE) should be false",
                SystemUtilities.hasAvailableMemory(Long.MAX_VALUE));
    }
}
