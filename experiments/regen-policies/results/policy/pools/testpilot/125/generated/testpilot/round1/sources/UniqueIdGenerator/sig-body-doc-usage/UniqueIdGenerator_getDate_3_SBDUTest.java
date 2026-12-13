package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate(long)}.
 */
public class UniqueIdGenerator_getDate_3_SBDUTest {

    @Test
    public void testGetDate() {
        // Test with a real generated ID
        long generatedId = UniqueIdGenerator.getUniqueId();
        Date expectedFromGenerated = new Date(generatedId / 100_000);
        Date actualFromGenerated = UniqueIdGenerator.getDate(generatedId);
        assertEquals("Date extracted from a generated ID should match the expected timestamp",
                     expectedFromGenerated, actualFromGenerated);

        // Test with a manually constructed ID (timestamp + sequence + serverId)
        long timestamp = System.currentTimeMillis();   // milliseconds since epoch
        long sequence = 123;                           // 3‑digit sequence (0‑999)
        long serverId = 45;                            // 2‑digit server id (0‑99)

        // Build the ID according to the format used by UniqueIdGenerator:
        //   uniqueId = timestamp * 100_000 + sequence * 100 + serverId
        long manualId = timestamp * 100_000L + sequence * 100L + serverId;

        Date expectedManual = new Date(timestamp);
        Date actualManual = UniqueIdGenerator.getDate(manualId);
        assertEquals("Date extracted from a manually built ID should match the supplied timestamp",
                     expectedManual, actualManual);
    }
}
