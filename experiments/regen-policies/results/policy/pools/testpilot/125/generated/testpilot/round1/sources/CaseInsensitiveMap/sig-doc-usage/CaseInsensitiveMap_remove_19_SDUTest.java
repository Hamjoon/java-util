package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_19_SDUTest {

    @Test
    public void testRemove() {
        // Create a case‑insensitive map and populate it with mixed‑case keys.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("KEYTWO", 2);

        // 1. Successful removal: key differs only by case, value matches.
        boolean removed = map.remove("keyone", 1);
        assertTrue("Removal should succeed for matching key (case‑insensitive) and value", removed);
        assertFalse("Map should no longer contain the removed key", map.containsKey("KEYONE"));
        assertFalse("Map should no longer contain the removed key (any case)", map.containsKey("keyone"));

        // The other entry must still be present.
        assertTrue("Map should still contain the untouched entry", map.containsKey("KEYTWO"));

        // 2. Failed removal: key matches (case‑insensitive) but value does not.
        boolean notRemoved = map.remove("keytwo", 99);
        assertFalse("Removal should fail when the supplied value does not match the stored value", notRemoved);
        assertTrue("Map must still contain the entry after a failed removal", map.containsKey("KEYTWO"));

        // 3. Failed removal with both key case‑variation and wrong value.
        boolean alsoNotRemoved = map.remove("KeYtWo", 99);
        assertFalse("Removal should fail when both key case and value are incorrect", alsoNotRemoved);
        assertTrue("Entry must remain after another failed removal", map.containsKey("KEYTWO"));

        // 4. Successful removal of the remaining entry.
        assertTrue("Final removal with correct key (any case) and value should succeed", map.remove("KEYTWO", 2));
        assertTrue("Map should be empty after removing all entries", map.isEmpty());
    }
}
