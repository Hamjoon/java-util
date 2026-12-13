package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

public class UniqueIdGenerator_getDate19_4_SBUTest {

    @Test
    public void testGetDate19() {
        // Known timestamp (2021-01-01T00:00:00.123Z)
        long timestampMs = 1609459200123L;
        // Construct a uniqueId that contains only the timestamp part (sequence and serverId = 0)
        long uniqueId = timestampMs * 1_000_000L;

        // Expected Date derived directly from the timestamp
        Date expected = new Date(timestampMs);

        // Actual Date returned by the method under test
        Date actual = UniqueIdGenerator.getDate19(uniqueId);

        // Verify that the dates are equal
        assertEquals("The Date extracted from the uniqueId should match the original timestamp",
                     expected, actual);

        // Additional sanity check using a randomly generated uniqueId
        long randomId = UniqueIdGenerator.getUniqueId19();
        Date fromRandom = UniqueIdGenerator.getDate19(randomId);
        // The extracted timestamp should be the randomId divided by 1_000_000
        Date expectedFromRandom = new Date(randomId / 1_000_000L);
        assertEquals("Date derived from a random uniqueId should match the calculated timestamp",
                     expectedFromRandom, fromRandom);
    }
}
