package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_19_SBDUTest {

    @Test
    public void testRemove() {
        // Create a map and populate it with both String and non‑String keys
        CaseInsensitiveMap<Object, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("KeyTwo", 2);
        map.put(123, 3);               // non‑String key

        // 1. Case‑insensitive removal succeeds when the value matches
        boolean removedCaseInsensitive = map.remove("keyone", 1);
        assertTrue("Removal should succeed for case‑insensitive key with matching value", removedCaseInsensitive);
        assertFalse("KeyOne should no longer be present after removal", map.containsKey("KeyOne"));

        // 2. Removal fails when the supplied value does not match the stored value
        boolean notRemovedWrongValue = map.remove("KEYTWO", 99);
        assertFalse("Removal should fail when the value does not match", notRemovedWrongValue);
        assertTrue("KeyTwo must still be present after failed removal", map.containsKey("KeyTwo"));

        // 3. Removal works for non‑String keys (delegated directly to the underlying map)
        boolean removedNonString = map.remove(123, 3);
        assertTrue("Removal should succeed for non‑String key with matching value", removedNonString);
        assertFalse("Integer key 123 should no longer be present after removal", map.containsKey(123));
    }
}
