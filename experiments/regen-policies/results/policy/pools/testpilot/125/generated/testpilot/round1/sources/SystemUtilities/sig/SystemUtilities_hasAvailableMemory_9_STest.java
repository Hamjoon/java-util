package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_hasAvailableMemory_9_STest {

    @Test
    public void testHasAvailableMemory() {
        // A request for 0 bytes should always be satisfied.
        assertTrue("Zero bytes should be reported as available", 
                   SystemUtilities.hasAvailableMemory(0L));

        // A request for an absurdly large amount of memory should never be satisfied.
        // Long.MAX_VALUE is far beyond any realistic JVM heap size.
        assertFalse("An excessively large request should be reported as unavailable", 
                    SystemUtilities.hasAvailableMemory(Long.MAX_VALUE));
    }
}
