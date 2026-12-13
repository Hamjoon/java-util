package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate19(long)}.
 */
public class UniqueIdGenerator_getDate19_4_SBDUTest {

    @Test
    public void testGetDate19() {
        // ----- Test with a freshly generated ID -----
        long generatedId = UniqueIdGenerator.getUniqueId19();
        // The implementation extracts the timestamp by dividing by 1_000_000
        Date expectedFromGenerated = new Date(generatedId / 1_000_000L);
        Date actualFromGenerated = UniqueIdGenerator.getDate19(generatedId);
        assertEquals("Date extracted from a freshly generated ID should match the expected timestamp",
                     expectedFromGenerated, actualFromGenerated);

        // ----- Test with a known deterministic ID -----
        // Choose a concrete timestamp (milliseconds since epoch)
        long knownTimestamp = 1_234_567_890_123L; // e.g. 2009‑02‑13T23:31:30.123Z
        // Build an ID that would be produced by getUniqueId19 for this timestamp.
        // The algorithm used in getDate19 simply divides by 1_000_000, so we can
        // reverse‑engineer an ID by multiplying the timestamp by 1_000_000.
        long deterministicId = knownTimestamp * 1_000_000L;
        Date expectedFromDeterministic = new Date(knownTimestamp);
        Date actualFromDeterministic = UniqueIdGenerator.getDate19(deterministicId);
        assertEquals("Date extracted from a deterministic ID should equal the known timestamp",
                     expectedFromDeterministic, actualFromDeterministic);
    }
}
