package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_entrySet_24_SBTest {

    @Test
    public void testEntrySet() {
        // Create a map instance – supply a backing ConcurrentMap as required by the constructor
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<String, String>()) {};

        // Populate the map – include null key and null value to exercise the null‑masking logic
        map.put("one", "1");
        map.put(null, "nullKey");
        map.put("two", null);

        // 1. entrySet size reflects the map size
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertEquals("entrySet size should match map size", 3, entrySet.size());

        // 2. iterator returns all entries with correct un‑masked keys/values
        boolean foundOne = false, foundNullKey = false, foundTwo = false;
        for (Map.Entry<String, String> e : entrySet) {
            if ("one".equals(e.getKey())) {
                foundOne = true;
                assertEquals("value for key 'one' must be '1'", "1", e.getValue());
            } else if (e.getKey() == null) {
                foundNullKey = true;
                assertEquals("value for null key must be 'nullKey'", "nullKey", e.getValue());
            } else if ("two".equals(e.getKey())) {
                foundTwo = true;
                assertNull("value for key 'two' must be null", e.getValue());
            }
        }
        assertTrue("entrySet must contain entry for key 'one'", foundOne);
        assertTrue("entrySet must contain entry for null key", foundNullKey);
        assertTrue("entrySet must contain entry for key 'two'", foundTwo);

        // 3. contains() works with a matching entry (including nulls)
        assertTrue("entrySet should contain matching entry",
                entrySet.contains(new AbstractMap.SimpleEntry<>("one", "1")));
        assertTrue("entrySet should contain matching entry with null key",
                entrySet.contains(new AbstractMap.SimpleEntry<>(null, "nullKey")));
        assertTrue("entrySet should contain matching entry with null value",
                entrySet.contains(new AbstractMap.SimpleEntry<>("two", null)));

        // 4. setValue on an entry updates the underlying map
        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            if ("one".equals(e.getKey())) {
                String old = e.setValue("ONE");
                assertEquals("old value should be '1'", "1", old);
                break;
            }
        }
        assertEquals("map must reflect updated value", "ONE", map.get("one"));

        // 5. remove(entry) removes the mapping from the map
        boolean removed = entrySet.remove(new AbstractMap.SimpleEntry<>(null, "nullKey"));
        assertTrue("remove should succeed for existing entry", removed);
        assertFalse("map must no longer contain the null key", map.containsKey(null));
        assertEquals("size must shrink after removal", 2, entrySet.size());

        // 6. clear() empties the map
        entrySet.clear();
        assertTrue("map must be empty after clear", map.isEmpty());
        assertEquals("entrySet must be empty after clear", 0, entrySet.size());
    }
}
