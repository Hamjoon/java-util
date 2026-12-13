package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_20_SDTest {

    @Test
    public void testReplace() {
        // Create a case‑insensitive map and populate it with a single entry.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);

        // 1. Successful replacement using a differently‑cased key.
        boolean replaced = map.replace("key", 1, 2);
        assertTrue("replace should return true when old value matches", replaced);
        assertEquals("Value should be updated to the new value", Integer.valueOf(2), map.get("KEY"));

        // 2. Attempted replacement where the old value does NOT match.
        boolean notReplaced = map.replace("KEY", 3, 4);
        assertFalse("replace should return false when old value does not match", notReplaced);
        // Ensure the original value is unchanged.
        assertEquals("Value should remain unchanged after failed replace", Integer.valueOf(2), map.get("key"));

        // 3. Attempted replacement on a non‑existent key.
        boolean missingKey = map.replace("nonexistent", 0, 5);
        assertFalse("replace should return false when the key is absent", missingKey);
        // Verify map still contains only the original entry.
        assertEquals("Map size should remain unchanged", 1, map.size());
        assertTrue("Original key should still be present", map.containsKey("Key"));
        assertEquals("Original value should still be present", Integer.valueOf(2), map.get("Key"));
    }
}
