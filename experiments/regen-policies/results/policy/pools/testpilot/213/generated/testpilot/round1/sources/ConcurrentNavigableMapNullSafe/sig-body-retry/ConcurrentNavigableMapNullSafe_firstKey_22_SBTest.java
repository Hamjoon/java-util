package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_firstKey_22_SBTest {

    @Test
    public void testFirstKey() {
        // Scenario 1: map contains a null key – firstKey() should return the smallest non‑null key
        // (the current implementation treats null as a non‑existent entry for ordering purposes)
        ConcurrentNavigableMapNullSafe<String, Integer> mapWithNull = new ConcurrentNavigableMapNullSafe<>();
        mapWithNull.put(null, 1);
        mapWithNull.put("a", 2);
        mapWithNull.put("b", 3);
        assertEquals("When a null key is present, firstKey() must return the smallest non‑null key",
                     "a", mapWithNull.firstKey());

        // Scenario 2: map does NOT contain a null key – firstKey() should return the smallest non‑null key
        ConcurrentNavigableMapNullSafe<String, Integer> mapWithoutNull = new ConcurrentNavigableMapNullSafe<>();
        mapWithoutNull.put("c", 4);
        mapWithoutNull.put("d", 5);
        assertEquals("When no null key is present, firstKey() must return the smallest key",
                     "c", mapWithoutNull.firstKey());
    }
}
