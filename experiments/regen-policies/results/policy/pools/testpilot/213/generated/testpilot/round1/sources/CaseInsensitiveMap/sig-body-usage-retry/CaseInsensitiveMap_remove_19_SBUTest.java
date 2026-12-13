package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_19_SBUTest {

    @Test
    public void testRemove() {
        // Create a case‑insensitive map and populate it with keys that differ only by case
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "Value1");
        map.put("KEYTWO", "Value2");

        // 1. Successful conditional removal: key supplied in a different case, value matches
        boolean removed = map.remove("keyone", "Value1");
        assertTrue("Removal should succeed when key matches case‑insensitively and value matches", removed);
        assertFalse("Key should no longer be present after successful removal", map.containsKey("KEYONE"));
        assertEquals("Map should contain exactly one entry after removal", 1, map.size());

        // 2. Unsuccessful conditional removal: key matches but value does not
        boolean notRemoved = map.remove("keytwo", "WrongValue");
        assertFalse("Removal should fail when the supplied value does not match the stored value", notRemoved);
        assertTrue("Key must remain in the map after a failed removal", map.containsKey("keytwo"));
        assertEquals("Map size must remain unchanged after failed removal", 1, map.size());

        // 3. Successful removal with exact case (still works) and matching value
        boolean removedAgain = map.remove("KEYTWO", "Value2");
        assertTrue("Removal should succeed with exact case and matching value", removedAgain);
        assertTrue("Map should be empty after removing the last entry", map.isEmpty());
    }
}
