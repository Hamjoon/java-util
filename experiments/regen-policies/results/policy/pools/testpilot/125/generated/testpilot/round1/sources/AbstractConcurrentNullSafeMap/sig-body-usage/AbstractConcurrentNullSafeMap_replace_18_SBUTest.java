package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_replace_18_SBUTest {

    @Test
    public void testReplace() {
        // Create a null‑safe concurrent map instance
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentHashMapNullSafe<>();

        // 1. replace on a missing key should return null and not create an entry
        Integer missingPrev = map.replace("missing", 42);
        assertNull("replace on absent key must return null", missingPrev);
        assertNull("map must not contain the key after failed replace", map.get("missing"));

        // 2. replace on an existing key should return the old value and update the mapping
        map.put("key1", 10);
        Integer oldVal = map.replace("key1", 20);
        assertEquals("replace must return previous value", Integer.valueOf(10), oldVal);
        assertEquals("map must contain the new value after replace", Integer.valueOf(20), map.get("key1"));

        // 3. replace with a null key (null is allowed by the null‑safe map)
        map.put(null, 1);
        Integer prevNullKey = map.replace(null, 2);
        assertEquals("replace must return previous value for null key", Integer.valueOf(1), prevNullKey);
        assertEquals("null key must be updated to new value", Integer.valueOf(2), map.get(null));

        // 4. replace an existing key with a null value
        map.put("key2", 5);
        Integer prevToNull = map.replace("key2", null);
        assertEquals("replace must return previous non‑null value", Integer.valueOf(5), prevToNull);
        assertNull("value associated with key2 must now be null", map.get("key2"));
    }
}
