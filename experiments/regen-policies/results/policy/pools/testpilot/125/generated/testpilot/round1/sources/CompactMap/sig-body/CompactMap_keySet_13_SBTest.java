package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class CompactMap_keySet_13_SBTest {

    @Test
    public void testKeySet() {
        // create a map and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // obtain the key set view
        Set<String> ks = map.keySet();

        // size & contains
        assertEquals(3, ks.size());
        assertTrue(ks.contains("a"));
        assertTrue(ks.contains("b"));
        assertFalse(ks.contains("z"));

        // iterator returns all keys
        Set<String> iterated = new HashSet<>();
        ks.forEach(iterated::add);
        assertEquals(new HashSet<>(Arrays.asList("a", "b", "c")), iterated);

        // remove a key via the set view
        assertTrue(ks.remove("b"));
        assertFalse(map.containsKey("b"));
        assertEquals(2, ks.size());

        // removing a non‑existent key returns false and does not change size
        assertFalse(ks.remove("nonexistent"));
        assertEquals(2, ks.size());

        // removeAll – should delete "a" and ignore unknown element
        assertTrue(ks.removeAll(Arrays.asList("a", "unknown")));
        assertFalse(map.containsKey("a"));
        assertEquals(1, ks.size());

        // add more entries to test retainAll
        map.put("d", 4);
        map.put("e", 5);
        // now the key set contains "c", "d", "e"
        assertEquals(new HashSet<>(Arrays.asList("c", "d", "e")), new HashSet<>(ks));

        // retain only "c" and "e"
        assertTrue(ks.retainAll(Arrays.asList("c", "e")));
        assertTrue(map.containsKey("c"));
        assertTrue(map.containsKey("e"));
        assertFalse(map.containsKey("d"));
        assertEquals(2, ks.size());

        // clear the set – should clear the underlying map
        ks.clear();
        assertTrue(map.isEmpty());
        assertTrue(ks.isEmpty());
    }
}
