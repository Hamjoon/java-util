package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_20_SBUTest {

    @Test
    public void testReplace() {
        // Create a case‑insensitive map and populate it
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("NullKey", null);

        // 1. Successful replace using a different case for the key
        boolean replaced = map.replace("keyone", 1, 2);
        assertTrue("replace should return true when old value matches", replaced);
        assertEquals("Value should be updated to 2", Integer.valueOf(2), map.get("KEYONE"));

        // 2. Unsuccessful replace when old value does not match
        boolean notReplaced = map.replace("KeYOnE", 3, 4);
        assertFalse("replace should return false when old value does not match", notReplaced);
        assertEquals("Value should remain unchanged after failed replace", Integer.valueOf(2), map.get("keyone"));

        // 3. Replace when the existing value is null
        boolean nullReplaced = map.replace("nullkey", null, 5);
        assertTrue("replace should succeed when old value is null and matches", nullReplaced);
        assertEquals("Null value should be replaced with 5", Integer.valueOf(5), map.get("NULLKEY"));
    }
}
