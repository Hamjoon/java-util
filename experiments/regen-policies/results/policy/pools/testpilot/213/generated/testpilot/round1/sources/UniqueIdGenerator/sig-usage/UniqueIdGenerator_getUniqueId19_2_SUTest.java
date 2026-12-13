package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.time.Instant;

public class UniqueIdGenerator_getUniqueId19_2_SUTest {

    @Test
    public void testGetUniqueId19() {
        // Generate a first ID
        long id1 = UniqueIdGenerator.getUniqueId19();

        // Verify the ID is exactly 19 digits long
        String idStr = Long.toString(id1);
        assertEquals("ID should be 19 digits long", 19, idStr.length());

        // Verify the timestamp component (first 13 digits) is close to now
        long timestampPart = Long.parseLong(idStr.substring(0, 13));
        long now = System.currentTimeMillis();
        // Allow a small drift (e.g., 20 ms) due to execution time
        assertTrue("Timestamp part should be within 20 ms of current time",
                Math.abs(timestampPart - now) < 20);

        // Verify the sequence component (next 4 digits) is within expected range
        int sequence = Integer.parseInt(idStr.substring(13, 17));
        assertTrue("Sequence should be between 0 and 9999", sequence >= 0 && sequence <= 9999);

        // Verify the server‑ID component (last 2 digits) is within expected range
        int serverId = Integer.parseInt(idStr.substring(17, 19));
        assertTrue("Server ID should be between 0 and 99", serverId >= 0 && serverId <= 99);

        // Verify that the helper methods return the same timestamp
        Date date = UniqueIdGenerator.getDate19(id1);
        assertEquals("Date extracted from ID should match timestamp part", timestampPart, date.getTime());

        Instant instant = UniqueIdGenerator.getInstant19(id1);
        assertEquals("Instant extracted from ID should match timestamp part", timestampPart, instant.toEpochMilli());

        // Generate a second ID and ensure it is different (high‑throughput IDs must be unique)
        long id2 = UniqueIdGenerator.getUniqueId19();
        assertNotEquals("Two consecutive IDs must be different", id1, id2);
    }
}
