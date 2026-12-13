package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;
import java.util.ConcurrentModificationException;

public class CompactMap_keySet_14_SBDTest {

    @Test
    public void testKeySet() {
        // create and populate the map
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // obtain the key set view
        Set<String> keySet = map.keySet();

        // basic size / contains checks
        assertEquals("Initial size should be 3", 3, keySet.size());
        assertTrue("Key set should contain 'b'", keySet.contains("b"));
        assertFalse("Key set should not contain 'z'", keySet.contains("z"));

        // iterator works
        Iterator<String> it = keySet.iterator();
        assertTrue("Iterator should have at least one element", it.hasNext());
        String firstKey = it.next();
        assertNotNull("First key from iterator must not be null", firstKey);

        // removal via the set is reflected in the map
        boolean removed = keySet.remove("a");
        assertTrue("Removing existing key should return true", removed);
        assertFalse("Map should no longer contain removed key", map.containsKey("a"));
        assertEquals("Size after removal should be 2", 2, keySet.size());

        // clear via the set clears the map
        keySet.clear();
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertTrue("Key set should be empty after clear", keySet.isEmpty());

        // addition is not supported
        try {
            keySet.add("d");
            fail("Adding to the key set should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // concurrent‑modification detection on iterator
        map.put("x", 10);
        map.put("y", 20);
        Iterator<String> concurrentIt = map.keySet().iterator();
        // modify the map after iterator creation
        map.put("z", 30);
        try {
            concurrentIt.next();
            fail("Iterator should detect concurrent modification and throw ConcurrentModificationException");
        } catch (ConcurrentModificationException expected) {
            // expected path
        }
    }
}
