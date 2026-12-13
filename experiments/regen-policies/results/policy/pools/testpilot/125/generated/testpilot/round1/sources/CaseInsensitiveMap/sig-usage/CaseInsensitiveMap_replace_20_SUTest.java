package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_20_SUTest {

    @Test
    public void testReplace() {
        // Create a case‑insensitive map and add an entry with mixed‑case key
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 10);

        // 1. Successful replace using a different case for the key
        boolean replaced = map.replace("keyone", 10, 20);
        assertTrue("replace should return true when the old value matches", replaced);
        assertEquals("Value should be updated to the new value", Integer.valueOf(20), map.get("KEYONE"));

        // 2. Unsuccessful replace when the old value does not match
        boolean notReplaced = map.replace("KEYONE", 10, 30);
        assertFalse("replace should return false when the old value does not match", notReplaced);
        assertEquals("Value should remain unchanged after a failed replace", Integer.valueOf(20), map.get("keyone"));

        // 3. Replace when the current value is null
        map.put("NullKey", null);
        boolean nullReplaced = map.replace("nullkey", null, 5);
        assertTrue("replace should succeed when old value is null and matches", nullReplaced);
        assertEquals("Value should be set to the new non‑null value", Integer.valueOf(5), map.get("NULLKEY"));

        // 4. Replace to a null value
        boolean toNull = map.replace("nullkey", 5, null);
        assertTrue("replace should succeed when setting a new null value", toNull);
        assertNull("Value should be null after replacement with null", map.get("nullkey"));
    }
}
