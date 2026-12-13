package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_replace_17_SBUTest {

    @Test
    public void testReplace() {
        // Concrete implementation of the abstract null‑safe map.
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentHashMapNullSafe<>();

        // 1. replace on a missing key – should return false and leave the map unchanged.
        assertFalse("replace should fail when key is absent", map.replace("missing", 1, 2));
        assertNull("no entry should have been created", map.get("missing"));

        // 2. replace a null value with a non‑null value – should succeed.
        map.putIfAbsent("nullKey", null);
        assertTrue("replace should succeed when old value is null and matches", map.replace("nullKey", null, 100));
        assertEquals("value should be updated to 100", Integer.valueOf(100), map.get("nullKey"));

        // 3. replace with a mismatching old value – should fail and keep the original value.
        map.putIfAbsent("mismatch", 10);
        assertFalse("replace should fail when old value does not match", map.replace("mismatch", 5, 20));
        assertEquals("original value must remain unchanged", Integer.valueOf(10), map.get("mismatch"));

        // 4. replace a null value with another null value – should succeed (no‑op but returns true).
        map.putIfAbsent("nullToNull", null);
        assertTrue("replace should succeed when both old and new values are null", map.replace("nullToNull", null, null));
        assertNull("value should still be null", map.get("nullToNull"));
    }
}
