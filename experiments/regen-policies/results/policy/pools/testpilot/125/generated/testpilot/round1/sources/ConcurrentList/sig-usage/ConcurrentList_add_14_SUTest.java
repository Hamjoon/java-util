package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.*;
import java.util.*;

public class ConcurrentList_add_14_SUTest {

    @Test
    public void testAdd() throws Exception {
        // Simple sequential adds
        ConcurrentList<String> list = new ConcurrentList<>();
        assertTrue("First add should return true", list.add("first"));
        assertTrue("Second add (null) should return true", list.add(null));
        assertTrue("Third add should return true", list.add("second"));

        // Verify size and contents
        assertEquals("List size after three adds", 3, list.size());
        assertTrue("List should contain \"first\"", list.contains("first"));
        assertTrue("List should contain null", list.contains(null));
        assertTrue("List should contain \"second\"", list.contains("second"));

        // Concurrent adds – ensure thread‑safety of add()
        ExecutorService executor = Executors.newFixedThreadPool(4);
        List<Callable<Boolean>> tasks = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            final int idx = i;
            tasks.add(() -> list.add("concurrent-" + idx));
        }
        List<Future<Boolean>> results = executor.invokeAll(tasks);
        executor.shutdown();
        assertTrue("Executor should terminate", executor.awaitTermination(5, TimeUnit.SECONDS));

        // All tasks should have reported success
        for (Future<Boolean> f : results) {
            assertTrue("Each concurrent add should return true", f.get());
        }

        // Verify that all concurrently added elements are present
        for (int i = 0; i < 100; i++) {
            assertTrue("List should contain concurrent element " + i,
                       list.contains("concurrent-" + i));
        }

        // Final size check (3 previous + 100 concurrent)
        assertEquals("Final list size after concurrent adds", 103, list.size());
    }
}
