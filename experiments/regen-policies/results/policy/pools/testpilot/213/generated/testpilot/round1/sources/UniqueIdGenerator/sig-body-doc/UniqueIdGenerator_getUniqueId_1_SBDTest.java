package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId()}.
 * <p>
 * The test verifies that:
 * <ul>
 *   <li>IDs are strictly monotonically increasing.</li>
 *   <li>The server‑id component (last two decimal digits) stays constant.</li>
 *   <li>No duplicate IDs are produced in a rapid succession.</li>
 * </ul>
 */
public class UniqueIdGenerator_getUniqueId_1_SBDTest {

    @Test
    public void testGetUniqueId() {
        // Capture the first generated id and derive the server id component.
        long firstId = UniqueIdGenerator.getUniqueId();
        int serverId = (int) (firstId % 100); // last two decimal digits

        // Verify a short sequence of IDs is strictly increasing and keeps the same server id.
        long previous = firstId;
        for (int i = 1; i < 20; i++) {
            long current = UniqueIdGenerator.getUniqueId();

            // IDs must be monotonically increasing.
            assertTrue("ID should be greater than the previous one", current > previous);

            // Server id component must stay constant.
            assertEquals("Server id component changed", serverId, (int) (current % 100));

            // The difference between successive IDs should be at least 100
            // (because the sequence part is multiplied by 100).
            long diff = current - previous;
            assertTrue("Difference between successive IDs is too small", diff >= 100);

            previous = current;
        }

        // Generate a larger batch and ensure all IDs are unique.
        Set<Long> seen = new HashSet<>();
        // Include the first id already generated.
        seen.add(firstId);
        for (int i = 0; i < 1000; i++) {
            long id = UniqueIdGenerator.getUniqueId();
            assertTrue("Duplicate ID detected", seen.add(id));
        }
    }
}
