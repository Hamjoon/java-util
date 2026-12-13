package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_7_SBTest {

    @Test
    public void testRemove() {
        // Create a CaseInsensitiveMap and populate it with mixed‑case String keys
        // and a non‑String key to verify both code paths.
        CaseInsensitiveMap<Object, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("KEYTWO", 2);
        map.put(3, 3);               // non‑String key

        // ---- Remove using a different case (String key) ----
        // The map should treat "keyone" the same as "KeyOne".
        Integer removedValue = map.remove("keyone");
        assertEquals("Removing with different case should return the associated value", Integer.valueOf(1), removedValue);
        // The entry must no longer be present, regardless of case.
        assertFalse("Map should no longer contain the key after removal (any case)", map.containsKey("KeyOne"));
        assertFalse("Map should no longer contain the key after removal (any case)", map.containsKey("KEYONE"));
        assertNull("Getting the removed key should return null", map.get("kEyOnE"));

        // ---- Remove using the exact case (String key) ----
        removedValue = map.remove("KEYTWO");
        assertEquals("Exact‑case removal should also work", Integer.valueOf(2), removedValue);
        assertFalse("Key should be gone after removal", map.containsKey("keytwo"));
        assertNull("Getting the removed key should return null", map.get("keytwo"));

        // ---- Remove a non‑String key (Integer) ----
        removedValue = map.remove(3);
        assertEquals("Non‑String key removal should return the associated value", Integer.valueOf(3), removedValue);
        assertFalse("Integer key should be gone after removal", map.containsKey(3));

        // ---- Attempt to remove a non‑existent key ----
        assertNull("Removing a missing key should return null", map.remove("doesNotExist"));
        assertNull("Removing a missing non‑String key should return null", map.remove(999));
    }
}
