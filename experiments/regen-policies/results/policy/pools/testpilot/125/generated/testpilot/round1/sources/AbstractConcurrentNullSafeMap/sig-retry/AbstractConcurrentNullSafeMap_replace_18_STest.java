package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#replace(Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_replace_18_STest {

    @Test
    public void testReplace() {
        // Create a concrete instance of the abstract class using a simple ConcurrentHashMap delegate.
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<String, Integer>()) {
                    // No additional implementation needed – the abstract class already provides
                    // the required behavior via its constructor.
                };

        // 1. Normal replace – key present.
        map.put("a", 1);
        Integer old = map.replace("a", 2);
        assertEquals("replace should return the previous value when key is present",
                Integer.valueOf(1), old);
        assertEquals("value should be updated after replace",
                Integer.valueOf(2), map.get("a"));

        // 2. Replace on absent key – should return null and not create a mapping.
        Integer absentOld = map.replace("b", 3);
        assertNull("replace should return null when key is absent", absentOld);
        assertNull("no mapping should be created for absent key", map.get("b"));

        // 3. Replace with a null key – AbstractConcurrentNullSafeMap is null‑safe, so this should work.
        map.put(null, 5);
        Integer nullKeyOld = map.replace(null, 6);
        assertEquals("replace should handle null keys and return previous value",
                Integer.valueOf(5), nullKeyOld);
        assertEquals("null key value should be updated",
                Integer.valueOf(6), map.get(null));

        // 4. Replace when the existing value is null – should return null and set the new value.
        map.put("c", null);
        Integer nullValueOld = map.replace("c", 7);
        assertNull("replace should return null when the previous value was null", nullValueOld);
        assertEquals("value should be set even if previous value was null",
                Integer.valueOf(7), map.get("c"));
    }
}
