package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_20_SBDUTest {

    @Test
    public void testReplace() {
        // Create a case‑insensitive map and populate it with a known entry.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);               // original entry, mixed case

        // 1. Successful replace using a differently‑cased key.
        boolean replaced = map.replace("kEy", 1, 2);
        assertTrue("replace should succeed when old value matches", replaced);
        assertEquals("Value should be updated to the new value", Integer.valueOf(2), map.get("KEY"));

        // 2. Attempt to replace with a wrong old value – should fail and leave map unchanged.
        boolean notReplaced = map.replace("KEY", 99, 3);
        assertFalse("replace should fail when old value does not match", notReplaced);
        assertEquals("Value should remain unchanged after failed replace", Integer.valueOf(2), map.get("key"));

        // 3. Attempt to replace a non‑existent key – should also fail.
        boolean missingKey = map.replace("anotherKey", 0, 5);
        assertFalse("replace should fail when the key is absent", missingKey);
        assertNull("Map should not contain the missing key", map.get("anotherKey"));
    }
}
