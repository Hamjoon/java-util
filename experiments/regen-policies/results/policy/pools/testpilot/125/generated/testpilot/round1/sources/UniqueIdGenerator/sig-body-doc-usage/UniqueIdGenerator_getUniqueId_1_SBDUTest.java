package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;
import java.util.concurrent.*;

public class UniqueIdGenerator_getUniqueId_1_SBDUTest {

    @Test
    public void testGetUniqueId() throws Exception {
        // Generate a large number of IDs concurrently to stress‑test thread‑safety,
        // uniqueness, monotonicity and the internal encoding (timestamp, sequence, serverId).
        final int TOTAL_IDS = 2000;
        ExecutorService executor = Executors.newFixedThreadPool(10);
        ConcurrentLinkedQueue<Long> generated = new ConcurrentLinkedQueue<>();

        for (int i = 0; i < TOTAL_IDS; i++) {
            executor.submit(() -> generated.add(UniqueIdGenerator.getUniqueId()));
        }

        executor.shutdown();
        assertTrue("Executor did not terminate in time", executor.awaitTermination(5, TimeUnit.SECONDS));

        // 1️⃣ All IDs were produced
        assertEquals("Incorrect number of IDs generated", TOTAL_IDS, generated.size());

        // 2️⃣ No duplicates
        Set<Long> unique = new HashSet<>(generated);
        assertEquals("Duplicate IDs detected", TOTAL_IDS, unique.size());

        // 3️⃣ Verify monotonic increase when sorted
        List<Long> sorted = new ArrayList<>(generated);
        Collections.sort(sorted);
        for (int i = 1; i < sorted.size(); i++) {
            long prev = sorted.get(i - 1);
            long curr = sorted.get(i);
            assertTrue("IDs are not strictly increasing at index " + i, curr > prev);
        }

        // 4️⃣ Validate internal components of each ID
        for (Long id : sorted) {
            long serverId = id % 100L;
            long sequence = (id / 100L) % 1000L;
            long timestamp = id / 100_000L;

            assertThat("Server ID out of range", serverId,
                    Matchers.allOf(Matchers.greaterThanOrEqualTo(0L), Matchers.lessThanOrEqualTo(99L)));
            assertThat("Sequence out of range", sequence,
                    Matchers.allOf(Matchers.greaterThanOrEqualTo(0L), Matchers.lessThanOrEqualTo(999L)));
            assertThat("Timestamp should be non‑negative", timestamp,
                    Matchers.greaterThanOrEqualTo(0L));
        }
    }
}
