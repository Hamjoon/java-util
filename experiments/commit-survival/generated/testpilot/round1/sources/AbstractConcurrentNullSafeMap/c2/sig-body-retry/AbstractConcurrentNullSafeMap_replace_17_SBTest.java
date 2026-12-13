package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#replace(Object, Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_replace_17_SBTest {

    @Test
    public void testReplace() {
        // Create a concrete instance of the abstract class using a plain ConcurrentHashMap as the backing store.
        // The cast is required because the constructor of AbstractConcurrentNullSafeMap expects a raw
        // ConcurrentMap (ConcurrentMap<Object,Object>) rather than a generified one.
        AbstractConcurrentNullSafeMap<String, String> map =
                new AbstractConcurrentNullSafeMap<String, String>((ConcurrentMap) new ConcurrentHashMap<String, String>()) {
                    // No additional behaviour required for the test.
                };

        // 1. Normal replace – key present and old value matches.
        map.put("A", "old");
        boolean replaced = map.replace("A", "old", "new");
        assertTrue("replace should return true when old value matches", replaced);
        assertEquals("new", map.get("A"));

        // 2. Replace with non‑matching old value – should fail and leave the entry unchanged.
        boolean notReplaced = map.replace("A", "wrong", "another");
        assertFalse("replace should return false when old value does not match", notReplaced);
        assertEquals("new", map.get("A")); // still the previous value

        // 3. Replace on a missing key – should return false.
        boolean missingKey = map.replace("missing", "any", "value");
        assertFalse("replace should return false when the key is absent", missingKey);
        assertNull(map.get("missing"));

        // 4. Null key and null old value – the map treats null specially, so this must succeed.
        map.put(null, null);
        boolean nullReplaced = map.replace(null, null, "notNull");
        assertTrue("replace should succeed for null key/oldValue when they match", nullReplaced);
        assertEquals("notNull", map.get(null));

        // 5. Null key with non‑null old value – should fail because the stored value is now "notNull".
        boolean nullFail = map.replace(null, null, "again");
        assertFalse("replace should fail when old value does not match for a null key", nullFail);
        assertEquals("notNull", map.get(null));
    }
}
