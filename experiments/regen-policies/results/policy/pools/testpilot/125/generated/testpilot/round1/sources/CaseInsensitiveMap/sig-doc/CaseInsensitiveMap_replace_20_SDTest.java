package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_20_SDTest {

    @Test
    public void testReplace() {
        // Create a case‑insensitive map and populate it
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);
        map.put("Another", 3);

        // Successful replacement using a differently‑cased key
        boolean replaced = map.replace("kEy", 1, 2);
        assertTrue("replace should return true when old value matches", replaced);
        assertEquals("Value should be updated to the new value", Integer.valueOf(2), map.get("KEY"));

        // Attempt replacement with a mismatching old value – should fail
        boolean notReplaced = map.replace("another", 4, 5);
        assertFalse("replace should return false when old value does not match", notReplaced);
        assertEquals("Original value must remain unchanged after failed replace", Integer.valueOf(3), map.get("ANOTHER"));

        // Attempt replacement for a non‑existent key – should also fail
        boolean missingKey = map.replace("missing", 0, 1);
        assertFalse("replace should return false when key is absent", missingKey);
        assertNull("No entry should be created for a missing key", map.get("missing"));
    }
}
