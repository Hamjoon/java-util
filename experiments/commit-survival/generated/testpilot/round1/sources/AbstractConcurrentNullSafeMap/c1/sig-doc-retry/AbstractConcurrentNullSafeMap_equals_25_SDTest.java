package com.cedarsoftware.util;

import com.cedarsoftware.util.concurrent.ConcurrentNullSafeHashMap;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_equals_25_SDTest {

    @Test
    public void testEquals() {
        // two maps with identical contents (order does not matter)
        ConcurrentNullSafeHashMap<String, Integer> map1 = new ConcurrentNullSafeHashMap<>();
        ConcurrentNullSafeHashMap<String, Integer> map2 = new ConcurrentNullSafeHashMap<>();

        map1.put("alpha", 10);
        map1.put("beta", 20);

        map2.put("beta", 20);
        map2.put("alpha", 10);

        // equality with another map having the same entries
        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));

        // inequality with a map that has different entries
        ConcurrentNullSafeHashMap<String, Integer> map3 = new ConcurrentNullSafeHashMap<>();
        map3.put("alpha", 10);               // missing "beta"
        assertFalse(map1.equals(map3));

        // inequality with null
        assertFalse(map1.equals(null));

        // inequality with an object of a different type
        assertFalse(map1.equals("not a map"));

        // reflexivity – a map must be equal to itself
        assertTrue(map1.equals(map1));
    }
}
