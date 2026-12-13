package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.NavigableSet;

public class ConcurrentNavigableSetNullSafe_pollFirst_6_STest {

    @Test
    public void testPollFirst() {
        // Arrange: create a thread‑safe navigable set and wrap it with the null‑safe wrapper
        NavigableSet<Integer> underlying = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(underlying);

        // Populate the set with unordered values
        set.add(5);
        set.add(1);
        set.add(3);

        // Act & Assert: first poll should return the smallest element (1)
        Integer first = set.pollFirst();
        assertEquals("pollFirst should return the smallest element", Integer.valueOf(1), first);
        assertFalse("Element 1 should have been removed", set.contains(1));
        assertEquals("Set size should be 2 after first poll", 2, set.size());

        // Act & Assert: second poll should return the next smallest element (3)
        Integer second = set.pollFirst();
        assertEquals("Second pollFirst should return the next smallest element", Integer.valueOf(3), second);
        assertFalse("Element 3 should have been removed", set.contains(3));
        assertEquals("Set size should be 1 after second poll", 1, set.size());

        // Act & Assert: third poll should return the remaining element (5)
        Integer third = set.pollFirst();
        assertEquals("Third pollFirst should return the last remaining element", Integer.valueOf(5), third);
        assertFalse("Element 5 should have been removed", set.contains(5));
        assertEquals("Set should be empty after third poll", 0, set.size());

        // Act & Assert: polling an empty set should return null, not throw
        Integer emptyPoll = set.pollFirst();
        assertNull("pollFirst on an empty set should return null", emptyPoll);
    }
}
