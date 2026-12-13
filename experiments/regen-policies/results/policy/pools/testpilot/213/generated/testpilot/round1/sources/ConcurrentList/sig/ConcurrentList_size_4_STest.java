package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.*;

public class ConcurrentList_size_4_STest {

    @Test
    public void testSize() throws Exception {
        // Initial empty list
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertEquals("Size should be 0 for a newly created list", 0, list.size());

        // Add a couple of elements and verify size increments
        list.add(1);
        list.add(2);
        assertEquals("Size should reflect two added elements", 2, list.size());

        // Remove an element and verify size decrements
        list.remove(Integer.valueOf(1));
        assertEquals("Size should be 1 after removing one element", 1, list.size());

        // Stress test with concurrent additions
        final int threadCount = 10;
        final int perThreadAdds = 100;
        Thread[] threads = new Thread[threadCount];

        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < perThreadAdds; j++) {
                    list.add(j);
                }
            });
            threads[i].start();
        }

        // Wait for all threads to finish
        for (Thread t : threads) {
            t.join();
        }

        // Expected size: 1 (remaining from earlier) + threadCount * perThreadAdds
        int expectedSize = 1 + threadCount * perThreadAdds;
        assertEquals("Size should reflect all concurrent additions", expectedSize, list.size());
    }
}
