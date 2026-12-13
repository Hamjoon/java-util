package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_20_SDUTest {

    @Test
    public void testReplace() {
        // Create a case‑insensitive map and populate it with mixed‑case keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Apple", 1);
        map.put("Banana", 2);
        map.put("Cherry", null);   // null value entry

        // 1. Successful replace using a different case for the key
        boolean replaced = map.replace("aPPle", 1, 10);
        assertTrue("replace should succeed when old value matches (case‑insensitive key)", replaced);
        assertEquals(Integer.valueOf(10), map.get("APPLE")); // retrieval also case‑insensitive

        // 2. Attempt to replace with wrong old value – should fail and leave map unchanged
        boolean notReplaced = map.replace("banana", 99, 20);
        assertFalse("replace should fail when old value does not match", notReplaced);
        assertEquals(Integer.valueOf(2), map.get("BANANA"));

        // 3. Replace a null value with a non‑null value
        boolean nullReplaced = map.replace("CHERRY", null, 30);
        assertTrue("replace should succeed when old value is null and matches", nullReplaced);
        assertEquals(Integer.valueOf(30), map.get("cherry"));

        // 4. Attempt to replace a non‑existent key – should return false
        boolean missingKey = map.replace("Durian", 0, 5);
        assertFalse("replace should return false when key is absent", missingKey);
        assertNull("map should not contain the missing key", map.get("Durian"));

        // 5. Verify that the map still respects case‑insensitivity for subsequent operations
        map.put("eLDeR", 40);
        assertTrue(map.containsKey("ELDER"));
        assertTrue(map.replace("elder", 40, 50));
        assertEquals(Integer.valueOf(50), map.get("ELDER"));
    }
}
