package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_isEmpty_5_SBUTest {

    @Test
    public void testIsEmpty() throws Exception {
        // A newly created ConcurrentList must be empty.
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertTrue("New list should be empty", list.isEmpty());

        // After adding an element it must report non‑empty.
        list.add(42);
        assertFalse("List with one element should not be empty", list.isEmpty());

        // Removing the element should bring it back to empty.
        list.remove(0);
        assertTrue("List after removing the only element should be empty", list.isEmpty());

        // Bulk add and clear operations.
        list.addAll(java.util.Arrays.asList(1, 2, 3));
        assertFalse("List after bulk add should not be empty", list.isEmpty());

        list.clear();
        assertTrue("List after clear() should be empty", list.isEmpty());

        // Verify that isEmpty works correctly under concurrent modifications.
        // We'll start several threads that add and then remove elements.
        final int threadCount = 5;
        Thread[] threads = new Thread[threadCount];
        for (int i = 0; i < threadCount; i++) {
            final int idx = i;
            threads[i] = new Thread(() -> {
                list.add(idx);
                // Small pause to increase interleaving chance
                try { Thread.sleep(10); } catch (InterruptedException ignored) {}
                list.remove(Integer.valueOf(idx));
            });
            threads[i].start();
        }
        // Wait for all threads to finish.
        for (Thread t : threads) {
            t.join();
        }
        // After all concurrent adds/removes the list must be empty again.
        assertTrue("List should be empty after concurrent add/remove operations", list.isEmpty());
    }
}
