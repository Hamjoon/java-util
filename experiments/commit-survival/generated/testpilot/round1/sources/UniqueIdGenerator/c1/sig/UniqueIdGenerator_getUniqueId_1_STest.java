// Use this package and copy the imports your test needs.
package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashSet;
import java.util.Set;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Test class for {@link UniqueIdGenerator#getUniqueId()}.
 */
public class UniqueIdGenerator_getUniqueId_1_STest {

    @Test
    public void testGetUniqueId() throws Exception {
        // 1. Basic sequential uniqueness
        long first = UniqueIdGenerator.getUniqueId();
        long second = UniqueIdGenerator.getUniqueId();
        assertNotEquals("Two consecutive IDs must differ", first, second);
        assertTrue("Second ID should be greater than the first", second > first);

        // 2. Generate a batch of IDs and ensure all are unique
        Set<Long> sequentialIds = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            long id = UniqueIdGenerator.getUniqueId();
            assertTrue("Duplicate ID found in sequential generation", sequentialIds.add(id));
        }

        // 3. Concurrent generation – IDs must still be unique across threads
        Callable<Long> task = UniqueIdGenerator::getUniqueId;
        ExecutorService executor = Executors.newFixedThreadPool(10);
        List<Future<Long>> futures = new ArrayList<>();

        // submit a number of tasks
        for (int i = 0; i < 200; i++) {
            futures.add(executor.submit(task));
        }
        executor.shutdown();

        Set<Long> concurrentIds = new HashSet<>();
        for (Future<Long> future : futures) {
            long id = future.get(); // may throw ExecutionException/InterruptedException
            assertTrue("Duplicate ID found in concurrent generation", concurrentIds.add(id));
        }
    }
}
