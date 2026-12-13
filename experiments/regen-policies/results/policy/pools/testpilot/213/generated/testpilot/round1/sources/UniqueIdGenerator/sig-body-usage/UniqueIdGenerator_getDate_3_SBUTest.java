package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.assertEquals;

public class UniqueIdGenerator_getDate_3_SBUTest {

    @Test
    public void testGetDate() {
        // ----- Test with a freshly generated unique ID -----
        long generatedId = UniqueIdGenerator.getUniqueId();
        Date expectedFromGenerated = new Date(generatedId / 100_000L);
        Date actualFromGenerated = UniqueIdGenerator.getDate(generatedId);
        assertEquals("Date extracted from generated ID should match expected timestamp",
                     expectedFromGenerated, actualFromGenerated);

        // ----- Test with a manually constructed ID (known timestamp, sequence, serverId) -----
        long knownTimestamp = 1_625_097_600_123L; // example epoch millis
        int knownSequence = 456;                 // 3‑digit sequence
        int knownServerId = 78;                  // 2‑digit server id

        // Build the ID according to the documented format:
        // uniqueId = timestampMs * 100_000 + sequence * 100 + serverId
        long manualId = knownTimestamp * 100_000L + knownSequence * 100L + knownServerId;

        Date expectedFromManual = new Date(knownTimestamp);
        Date actualFromManual = UniqueIdGenerator.getDate(manualId);
        assertEquals("Date extracted from manually built ID should equal the known timestamp",
                     expectedFromManual, actualFromManual);
    }
}
