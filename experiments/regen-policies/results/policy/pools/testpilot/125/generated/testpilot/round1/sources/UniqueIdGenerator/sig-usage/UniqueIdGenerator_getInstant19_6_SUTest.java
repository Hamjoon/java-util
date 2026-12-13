package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;

public class UniqueIdGenerator_getInstant19_6_SUTest {

    @Test
    public void testGetInstant19() {
        // ----- Test with a runtime‑generated ID -----
        long generatedId = UniqueIdGenerator.getUniqueId19();

        // The first 13 digits are the timestamp in milliseconds.
        long timestampMs = generatedId / 1_000_000L; // strip off 6 trailing digits (seq+server)
        Instant expectedInstant = Instant.ofEpochMilli(timestampMs);

        Instant actualInstant = UniqueIdGenerator.getInstant19(generatedId);
        assertEquals("Instant extracted from generated ID should match its timestamp part",
                     expectedInstant, actualInstant);

        // ----- Test with a hand‑crafted ID (known timestamp) -----
        long knownTimestamp = 1_609_459_200_123L; // 2021‑01‑01T00:00:00.123Z
        long sequence = 1234L;                  // 4‑digit sequence
        long serverId = 56L;                    // 2‑digit server identifier

        // Build the 19‑digit ID: timestamp(13) + sequence(4) + serverId(2)
        long manualId = knownTimestamp * 1_000_000L   // shift left 6 digits
                      + sequence * 100L               // shift left 2 digits
                      + serverId;

        Instant expectedManual = Instant.ofEpochMilli(knownTimestamp);
        Instant actualManual = UniqueIdGenerator.getInstant19(manualId);
        assertEquals("Instant extracted from manually built ID should match the known timestamp",
                     expectedManual, actualManual);
    }
}
