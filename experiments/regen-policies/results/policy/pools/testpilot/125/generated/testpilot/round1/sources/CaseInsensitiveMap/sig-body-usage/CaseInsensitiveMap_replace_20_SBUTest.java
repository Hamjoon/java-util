package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_20_SBUTest {

    @Test
    public void testReplace() {
        // Create a case‑insensitive map and populate it
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);
        map.put("nullKey", null);

        // 1. Successful replace with matching old value (case‑insensitive key)
        boolean replaced = map.replace("kEy", 1, 2);
        assertTrue("replace should return true when old value matches", replaced);
        assertEquals("value should be updated to new value", Integer.valueOf(2), map.get("KEY"));

        // 2. Unsuccessful replace when old value does not match
        boolean notReplaced = map.replace("KEY", 99, 3);
        assertFalse("replace should return false when old value does not match", notReplaced);
        assertEquals("value should remain unchanged after failed replace", Integer.valueOf(2), map.get("key"));

        // 3. Successful replace when the current value is null and oldValue is null
        boolean nullReplaced = map.replace("NULLKEY", null, 5);
        assertTrue("replace should succeed when old value is null and matches current null", nullReplaced);
        assertEquals("null value should be replaced with new value", Integer.valueOf(5), map.get("nullkey"));

        // 4. Unsuccessful replace when current value is null but oldValue is non‑null
        boolean nullMismatch = map.replace("nullKey", 0, 7);
        assertFalse("replace should fail when old value does not match null current value", nullMismatch);
        assertEquals("value should stay as previously set (5)", Integer.valueOf(5), map.get("NULLKEY"));
    }
}
