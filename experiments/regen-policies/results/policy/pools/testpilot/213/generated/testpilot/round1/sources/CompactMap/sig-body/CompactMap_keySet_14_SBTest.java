package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactMap_keySet_14_SBTest {

    @Test
    public void testKeySet() {
        // create a map and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // obtain the key set view
        Set<String> ks = map.keySet();

        // size reflects the map size
        assertEquals(3, ks.size());
        assertEquals(3, map.size());

        // contains works as expected
        assertTrue(ks.contains("a"));
        assertFalse(ks.contains("z"));

        // iterator returns all keys (order not guaranteed)
        Set<String> iterated = new HashSet<>();
        for (String k : ks) {
            iterated.add(k);
        }
        assertEquals(new HashSet<>(Arrays.asList("a", "b", "c")), iterated);

        // remove an existing key
        assertTrue(ks.remove("b"));
        assertFalse(map.containsKey("b"));
        assertEquals(2, ks.size());
        assertEquals(2, map.size());

        // remove a non‑existing key returns false and does not change size
        assertFalse(ks.remove("z"));
        assertEquals(2, ks.size());

        // removeAll removes a collection of keys
        ks.removeAll(Arrays.asList("a", "c"));
        assertTrue(map.isEmpty());
        assertTrue(ks.isEmpty());

        // repopulate the map for retainAll test
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        ks = map.keySet(); // get fresh view

        // retainAll should keep only the keys present in the supplied collection
        ks.retainAll(Arrays.asList("a", "d"));
        assertEquals(1, ks.size());
        assertTrue(map.containsKey("a"));
        assertFalse(map.containsKey("b"));
        assertFalse(map.containsKey("c"));

        // clear via the key set view empties the map
        ks.clear();
        assertTrue(map.isEmpty());
        assertTrue(ks.isEmpty());
    }
}
