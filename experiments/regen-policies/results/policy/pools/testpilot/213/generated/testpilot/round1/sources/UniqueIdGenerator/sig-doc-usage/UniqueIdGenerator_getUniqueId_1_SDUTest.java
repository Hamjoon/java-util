package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId()}.
 * <p>
 * The test verifies three important properties:
 * <ul>
 *   <li>Each call returns a distinct value.</li>
 *   <li>The values are monotonically increasing (no regression).</li>
 *   <li>The embedded timestamp corresponds (within a small tolerance) to the system clock at the moment of generation.</li>
 * </ul>
 */
public class UniqueIdGenerator_getUniqueId_1_SDUTest {

    @Test
    public void testGetUniqueId() {
        final int COUNT = 200;                     // number of IDs to generate
        long previousId = -1L;
        long previousTimestamp = -1L;

        for (int i = 0; i < COUNT; i++) {
            long id = UniqueIdGenerator.getUniqueId();

            // 1) IDs must be distinct and strictly increasing
            assertTrue("ID should be greater than previous ID", id > previousId);
            previousId = id;

            // 2) Extract the timestamp part and verify it is reasonable
            Date extracted = UniqueIdGenerator.getDate(id);
            assertNotNull("Extracted date must not be null", extracted);
            long extractedMs = extracted.getTime();

            // The extracted timestamp must be >= the timestamp of the previous ID
            assertTrue("Timestamp should be non‑decreasing", extractedMs >= previousTimestamp);
            previousTimestamp = extractedMs;

            // 3) The extracted timestamp should be close to the current system time.
            // Allow a tolerance of ±100 ms to accommodate execution delays.
            long now = System.currentTimeMillis();
            long diff = Math.abs(now - extractedMs);
            assertTrue(
                String.format("Extracted timestamp %d differs from now %d by %d ms (tolerance 100 ms)", extractedMs, now, diff),
                diff <= 100
            );
        }
    }
}
