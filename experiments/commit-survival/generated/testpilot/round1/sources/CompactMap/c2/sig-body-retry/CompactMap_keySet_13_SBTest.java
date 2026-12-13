package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactMap_keySet_13_SBTest {

    @Test
    public void testKeySet() {
        // Create a CompactMap and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        map.put("four", 4);

        // Obtain the keySet view
        Set<String> keySet = map.keySet();

        // 1. size() should reflect the map size
        assertEquals(4, keySet.size());
        assertEquals(4, map.size());

        // 2. contains() should delegate to map.containsKey()
        assertTrue(keySet.contains("two"));
        assertFalse(keySet.contains("five"));

        // 3. remove(Object) should delete the entry from the map
        assertTrue(keySet.remove("three"));
        assertFalse(map.containsKey("three"));
        assertEquals(3, keySet.size());
        assertEquals(3, map.size());

        // Removing a non‑existent key should return false and not change size
        assertFalse(keySet.remove("nonexistent"));
        assertEquals(3, keySet.size());

        // 4. clear() should empty both the set view and the underlying map
        keySet.clear();
        assertTrue(keySet.isEmpty());
        assertTrue(map.isEmpty());

        // Re‑populate for further collection tests
        map.put("a", 10);
        map.put("b", 20);
        map.put("c", 30);
        map.put("d", 40);
        Set<String> ks = map.keySet();

        // 5. removeAll(Collection) should remove all specified keys
        Collection<String> toRemove = Arrays.asList("a", "c", "x"); // "x" not present
        assertTrue(ks.removeAll(toRemove));
        assertFalse(ks.contains("a"));
        assertFalse(ks.contains("c"));
        assertTrue(ks.contains("b"));
        assertTrue(ks.contains("d"));
        assertEquals(2, ks.size());
        assertEquals(2, map.size());

        // 6. retainAll(Collection) should keep only the specified keys
        Collection<String> toRetain = Collections.singleton("b");
        assertTrue(ks.retainAll(toRetain));
        assertTrue(ks.contains("b"));
        assertFalse(ks.contains("d"));
        assertEquals(1, ks.size());
        assertEquals(1, map.size());

        // 7. iterator() should iterate over the remaining keys
        Iterator<String> it = ks.iterator();
        assertTrue(it.hasNext());
        assertEquals("b", it.next());
        assertFalse(it.hasNext());

        // 8. Verify that modifications via the map affect the set view
        // Adding a new entry through the map (keySet does not support add)
        map.put("e", 50);
        assertTrue(map.containsKey("e"));
        assertTrue(ks.contains("e"));
        assertEquals(2, ks.size());

        // Remove via iterator
        Iterator<String> it2 = ks.iterator();
        while (it2.hasNext()) {
            if ("b".equals(it2.next())) {
                it2.remove();
            }
        }
        assertFalse(map.containsKey("b"));
        assertEquals(1, ks.size());
        assertTrue(ks.contains("e"));
    }
}
