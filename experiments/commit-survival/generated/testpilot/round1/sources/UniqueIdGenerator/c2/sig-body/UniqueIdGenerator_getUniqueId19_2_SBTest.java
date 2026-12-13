package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId19()}.
 * <p>
 * The test invokes the method concurrently from several threads and verifies that
 * all returned identifiers are unique and positive.
 */
public class UniqueIdGenerator_getUniqueId19_2_SBTest {

    @Test
    public void testGetUniqueId19() throws Exception {
        final int threadCount = 10;
        final int idsPerThread = 200;
        final Set<Long> allIds = Collections.synchronizedSet(new HashSet<Long>());
        List<Thread> threads = new ArrayList<>();

        // Create and start threads that each request a number of IDs.
        for (int i = 0; i < threadCount; i++) {
            Thread t = new Thread(() -> {
                for (int j = 0; j < idsPerThread; j++) {
                    long id = UniqueIdGenerator.getUniqueId19();
                    // Each ID should be a positive number.
                    assertTrue("Generated ID should be positive", id > 0);
                    allIds.add(id);
                }
            });
            threads.add(t);
            t.start();
        }

        // Wait for all threads to finish.
        for (Thread t : threads) {
            t.join();
        }

        // Verify that the total number of distinct IDs equals the number of calls made.
        int expectedCount = threadCount * idsPerThread;
        assertEquals("All generated IDs must be unique", expectedCount, allIds.size());
    }
}
