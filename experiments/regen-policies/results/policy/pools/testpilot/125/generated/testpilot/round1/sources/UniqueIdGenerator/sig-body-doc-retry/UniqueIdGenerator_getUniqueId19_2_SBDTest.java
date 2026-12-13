package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId19()}.
 *
 * The test verifies:
 * <ul>
 *   <li>Returned IDs are positive 19‑digit numbers.</li>
 *   <li>IDs are strictly monotonically increasing.</li>
 *   <li>The timestamp component (13 digits) changes only when the system clock moves to the next millisecond.</li>
 *   <li>The sequence component (4 digits) resets after a millisecond boundary.</li>
 *   <li>The two‑digit server identifier matches the internal {@code serverId} field (treated as unsigned).</li>
 * </ul>
 */
public class UniqueIdGenerator_getUniqueId19_2_SBDTest {

    @Test
    public void testGetUniqueId19() throws Exception {
        // Obtain the private static serverId field via reflection for verification.
        // The field is a signed byte (or int) that is used as an unsigned value when building the ID.
        Field serverIdField = UniqueIdGenerator.class.getDeclaredField("serverId");
        serverIdField.setAccessible(true);
        int rawServerId = ((Number) serverIdField.get(null)).intValue();
        // Convert to the unsigned two‑digit representation that appears in the generated ID.
        int expectedServerId = (rawServerId & 0xFF) % 100;

        // First ID
        long id1 = UniqueIdGenerator.getUniqueId19();
        assertTrue("ID should be positive", id1 > 0);
        assertTrue("ID should be at least 19 digits", id1 >= 1_000_000_000_000_000_000L);
        assertEquals("Last two digits must equal serverId", expectedServerId, (int) (id1 % 100));

        // Second ID, generated immediately – should be in the same millisecond
        long id2 = UniqueIdGenerator.getUniqueId19();
        assertTrue("Second ID must be greater than first", id2 > id1);
        assertEquals("ServerId must stay constant", expectedServerId, (int) (id2 % 100));

        // Extract timestamp and sequence parts
        long timestamp1 = id1 / 1_000_000L;          // 13‑digit timestamp
        long timestamp2 = id2 / 1_000_000L;
        long sequence1 = (id1 / 100L) % 10_000L;    // 4‑digit sequence
        long sequence2 = (id2 / 100L) % 10_000L;

        // If both IDs were generated in the same millisecond, timestamps are equal and sequence increments by 1
        if (timestamp1 == timestamp2) {
            assertEquals("Sequence should increment by 1 within same millisecond",
                    sequence1 + 1, sequence2);
        } else {
            // In the unlikely case the clock advanced between calls, the sequence should have reset
            assertEquals("Sequence should reset after millisecond change", 0L, sequence2);
        }

        // Wait for the next millisecond to ensure timestamp changes
        long start = System.currentTimeMillis();
        while (System.currentTimeMillis() == start) {
            // busy‑wait – we only need a different millisecond
        }

        // Third ID – after a millisecond boundary
        long id3 = UniqueIdGenerator.getUniqueId19();
        assertTrue("Third ID must be greater than second", id3 > id2);
        assertEquals("ServerId must stay constant", expectedServerId, (int) (id3 % 100));

        long timestamp3 = id3 / 1_000_000L;
        long sequence3 = (id3 / 100L) % 10_000L;

        // Timestamp must have advanced (or at least not decreased)
        assertTrue("Timestamp should have advanced after sleep", timestamp3 >= timestamp2 + 1);
        // Sequence must have been reset to 0 for the new millisecond
        assertEquals("Sequence should reset to 0 after millisecond change", 0L, sequence3);
    }
}
