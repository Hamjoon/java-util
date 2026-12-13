package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_replace_17_SUTest {

    @Test
    public void testReplace() {
        // Use the concrete null‑safe map implementation provided by the library
        ConcurrentMap<String, Integer> map = new ConcurrentHashMapNullSafe<>();

        // 1. Simple successful replace
        map.put("key1", 1);
        boolean replaced = map.replace("key1", 1, 2);
        assertTrue("replace should succeed when old value matches", replaced);
        assertEquals(Integer.valueOf(2), map.get("key1"));

        // 2. Unsuccessful replace – old value does not match
        replaced = map.replace("key1", 1, 3);
        assertFalse("replace should fail when old value does not match", replaced);
        assertEquals(Integer.valueOf(2), map.get("key1")); // value unchanged

        // 3. Replace when the current value is null
        map.put("key2", null);
        replaced = map.replace("key2", null, 5);
        assertTrue("replace should succeed when old value is null and matches", replaced);
        assertEquals(Integer.valueOf(5), map.get("key2"));

        // 4. Replace on a missing key – should return false and not create the entry
        replaced = map.replace("missing", null, 10);
        assertFalse("replace should fail when key is absent", replaced);
        assertNull("no entry should be created for a failed replace", map.get("missing"));
    }
}
