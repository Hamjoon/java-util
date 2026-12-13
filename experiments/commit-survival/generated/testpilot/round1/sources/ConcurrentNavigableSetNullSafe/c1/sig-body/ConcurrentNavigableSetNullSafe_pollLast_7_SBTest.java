package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;

public class ConcurrentNavigableSetNullSafe_pollLast_7_SBTest {

    @Test
    public void testPollLast() {
        // 1. pollLast on an empty set should return null
        ConcurrentNavigableSetNullSafe<String> empty = new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());
        assertNull("pollLast on empty set must return null", empty.pollLast());

        // 2. pollLast should return the highest element and remove it
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());
        set.add("alpha");
        set.add("beta");
        assertEquals("beta", set.pollLast());   // highest element
        assertEquals("alpha", set.pollLast()); // next highest
        assertNull("set should be empty after removing all elements", set.pollLast());

        // 3. pollLast must correctly handle a stored null value
        ConcurrentNavigableSetNullSafe<String> nullSet = new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());
        nullSet.add(null);
        assertNull("pollLast should return null when the only element is a stored null", nullSet.pollLast());
        assertTrue("Set should be empty after polling the null element", nullSet.isEmpty());
    }
}
