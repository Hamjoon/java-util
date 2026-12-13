package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConcurrentSet_add_11_SBUTest {

    @Test
    public void testAdd() throws Exception {
        // Basic add / duplicate behavior
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue("First insertion of \"first\" should return true", set.add("first"));
        assertFalse("Duplicate insertion of \"first\" should return false", set.add("first"));

        // Null handling
        assertTrue("First insertion of null should return true", set.add(null));
        assertFalse("Duplicate insertion of null should return false", set.add(null));

        // Verify contents
        assertTrue("Set should contain \"first\"", set.contains("first"));
        assertTrue("Set should contain null", set.contains(null));
        assertEquals("Set should contain exactly two distinct elements", 2, set.size());

        // Simple concurrency test: two threads attempt to add the same element
        final ConcurrentSet<String> concurrentSet = new ConcurrentSet<>();
        Runnable addTask = () -> concurrentSet.add("concurrent");
        Thread t1 = new Thread(addTask);
        Thread t2 = new Thread(addTask);
        t1.start();
        t2.start();
        t1.join();
        t2.join();

        // Only one successful addition should have occurred
        assertEquals("Concurrent set should contain exactly one element after concurrent adds", 1, concurrentSet.size());
        assertTrue("Concurrent set should contain the added element", concurrentSet.contains("concurrent"));
    }
}
