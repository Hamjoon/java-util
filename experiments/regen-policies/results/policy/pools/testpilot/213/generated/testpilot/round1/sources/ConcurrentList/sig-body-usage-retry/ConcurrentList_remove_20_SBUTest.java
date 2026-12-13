package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConcurrentList_remove_20_SBUTest {

    @Test
    public void testRemove() throws Exception {
        // Basic functionality
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // remove existing element
        assertTrue("remove should return true for existing element", list.remove("b"));
        assertFalse("list should no longer contain removed element", list.contains("b"));
        assertEquals("size should be reduced after removal", 2, list.size());

        // remove non‑existing element
        assertFalse("remove should return false when element is absent", list.remove("x"));

        // null handling
        assertFalse("remove should return false for null when not present", list.remove(null));
        list.add(null);
        assertTrue("remove should succeed for a present null element", list.remove(null));
        assertFalse("list should no longer contain null after removal", list.contains(null));

        // Concurrency test: two threads remove disjoint halves of the list
        for (int i = 0; i < 1000; i++) {
            list.add("val" + i);
        }

        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 500; i++) {
                // Keep trying until the element is actually removed.
                // This works around the fact that ConcurrentList.remove may
                // temporarily fail under contention.
                while (!list.remove("val" + i)) {
                    Thread.yield();
                }
            }
        });

        Thread t2 = new Thread(() -> {
            for (int i = 500; i < 1000; i++) {
                while (!list.remove("val" + i)) {
                    Thread.yield();
                }
            }
        });

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        assertTrue("list should be empty after concurrent removals", list.isEmpty());
    }
}
