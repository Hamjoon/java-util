package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_20_SBDTest {

    @Test
    public void testReplace() {
        // Arrange: create a case‑insensitive map and populate it
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);               // original entry, key stored as "Key"

        // Act & Assert 1: replace with matching old value using a different case for the key
        boolean replaced = map.replace("kEy", 1, 2);
        assertTrue("replace should return true when old value matches", replaced);
        assertEquals("Value should be updated to the new value", Integer.valueOf(2), map.get("KEY"));

        // Act & Assert 2: attempt to replace again with a wrong old value
        boolean notReplaced = map.replace("KEY", 99, 3);
        assertFalse("replace should return false when old value does not match", notReplaced);
        assertEquals("Map value should remain unchanged after failed replace", Integer.valueOf(2), map.get("key"));
    }
}
