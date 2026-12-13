package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_21_SBTest {

    @Test
    public void testReplace() {
        // Create a case‑insensitive map and populate it with a known entry
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "value1");
        map.put("AnotherKey", "value2");

        // Replace using a different case for the key – should succeed
        String previous = map.replace("keyone", "newValue");
        assertEquals("The replace method should return the old value", "value1", previous);
        assertEquals("The new value should be stored under any case variation of the key",
                "newValue", map.get("KEYONE"));
        // Ensure other entries are untouched
        assertEquals("value2", map.get("anotherkey"));

        // Attempt to replace a key that does not exist – should return null and not add the entry
        String absentPrev = map.replace("missingKey", "someValue");
        assertNull("Replacing a non‑existent key should return null", absentPrev);
        assertFalse("The map should not contain the missing key after replace",
                map.containsKey("missingKey"));
        // Verify the map size is unchanged
        assertEquals("Map size should remain unchanged after failed replace", 2, map.size());
    }
}
