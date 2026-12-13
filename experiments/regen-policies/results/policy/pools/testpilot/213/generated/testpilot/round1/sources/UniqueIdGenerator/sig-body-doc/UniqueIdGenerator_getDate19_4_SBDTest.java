package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import java.util.Date;
import java.time.Instant;

import static org.junit.Assert.*;

public class UniqueIdGenerator_getDate19_4_SBDTest {

    @Test
    public void testGetDate19() {
        // Arrange: a known instant (2023-01-01T12:34:56.789Z)
        Instant instant = Instant.parse("2023-01-01T12:34:56.789Z");
        long expectedMillis = instant.toEpochMilli();

        // The UniqueIdGenerator encodes the timestamp in micro‑seconds (1_000_000 per millisecond)
        long uniqueId19Exact = expectedMillis * 1_000_000L;
        long uniqueId19WithRemainder = uniqueId19Exact + 123_456L; // extra microseconds should be ignored

        // Act: retrieve the Date from the generated IDs
        Date dateExact = UniqueIdGenerator.getDate19(uniqueId19Exact);
        Date dateWithRemainder = UniqueIdGenerator.getDate19(uniqueId19WithRemainder);

        // Assert: the returned Date must represent the original millisecond value
        assertEquals("Exact ID should yield the original timestamp",
                     expectedMillis, dateExact.getTime());

        // The method uses integer division, so any extra microseconds are truncated
        assertEquals("ID with extra microseconds should still yield the original timestamp",
                     expectedMillis, dateWithRemainder.getTime());
    }
}
