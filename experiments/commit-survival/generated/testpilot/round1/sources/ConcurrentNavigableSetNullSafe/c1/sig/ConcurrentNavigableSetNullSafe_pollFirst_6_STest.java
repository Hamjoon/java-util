package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_pollFirst_6_STest {

    @Test
    public void testPollFirst() {
        // Scenario 1: non‑empty set – pollFirst should return and remove the smallest element
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(5);
        set.add(2);
        set.add(9);

        Integer first = set.pollFirst();
        assertEquals(Integer.valueOf(2), first);   // smallest element
        assertFalse(set.contains(2));              // element must be removed
        assertEquals(2, set.size());               // size decreased

        // Scenario 2: empty set – pollFirst should return null
        ConcurrentNavigableSetNullSafe<Integer> empty = new ConcurrentNavigableSetNullSafe<>();
        assertNull(empty.pollFirst());
    }
}
