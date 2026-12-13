package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_20_SBTest {

    @Test
    public void testReplace() {
        // Create a case‑insensitive map and populate it with a known entry.
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "value1");

        // 1. Successful replace using a key with different case.
        boolean replaced = map.replace("kEy", "value1", "value2");
        assertTrue("Replace should succeed when the old value matches", replaced);
        assertEquals("value2", map.get("KEY")); // any case should retrieve the new value

        // 2. Replace should fail when the supplied old value does not match.
        boolean notReplaced = map.replace("KEY", "wrong", "value3");
        assertFalse("Replace should fail when the old value does not match", notReplaced);
        assertEquals("value2", map.get("key")); // value must remain unchanged

        // 3. Replace should fail for a key that is not present in the map.
        boolean nonExisting = map.replace("another", "any", "new");
        assertFalse("Replace should fail for a non‑existing key", nonExisting);
        assertNull("Map should not contain the non‑existing key", map.get("another"));
    }
}
