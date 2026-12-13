package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_firstKey_22_SBTest {

    @Test
    public void testFirstKey() {
        // Scenario 1: map contains a null key – firstKey() should return the smallest non‑null key
        // (ConcurrentNavigableMapNullSafe treats null as a special entry that is not part of the
        // natural ordering, therefore firstKey() returns the lowest regular key.)
        ConcurrentNavigableMapNullSafe<String, Integer> mapWithNull = new ConcurrentNavigableMapNullSafe<>();
        mapWithNull.put(null, 100);
        mapWithNull.put("b", 200);
        mapWithNull.put("a", 300);

        // Verify that the null key is indeed stored
        assertTrue("Map should contain the null key", mapWithNull.containsKey(null));

        // Verify that firstKey() returns the smallest non‑null key
        assertEquals("When a null key is present, firstKey() must return the smallest non‑null key",
                     "a", mapWithNull.firstKey());

        // Scenario 2: map contains only non‑null keys – firstKey() should return the smallest key
        ConcurrentNavigableMapNullSafe<String, Integer> mapWithoutNull = new ConcurrentNavigableMapNullSafe<>();
        mapWithoutNull.put("c", 1);
        mapWithoutNull.put("a", 2);
        mapWithoutNull.put("b", 3);
        assertEquals("When no null key is present, firstKey() must return the smallest key",
                     "a", mapWithoutNull.firstKey());
    }
}
