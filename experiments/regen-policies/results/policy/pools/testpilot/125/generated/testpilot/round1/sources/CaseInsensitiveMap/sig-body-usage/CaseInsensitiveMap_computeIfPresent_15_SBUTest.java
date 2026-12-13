package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_computeIfPresent_15_SBUTest {

    @Test
    public void testComputeIfPresent() {
        // Create a case‑insensitive map and put an entry with mixed case.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 10);

        // 1. Normal case‑insensitive lookup – the remapping function should be applied.
        Integer updated = map.computeIfPresent("kEy", (k, v) -> v + 5);
        assertEquals(Integer.valueOf(15), updated);
        // The stored value must be updated and still be reachable with any case.
        assertEquals(Integer.valueOf(15), map.get("KEY"));
        assertEquals(Integer.valueOf(15), map.get("key"));

        // 2. The function must NOT be invoked when the key is absent.
        final boolean[] invoked = {false};
        Integer absentResult = map.computeIfPresent("absent", (k, v) -> {
            invoked[0] = true;
            return 1;
        });
        assertNull(absentResult);
        assertFalse("Remapping function should not be invoked for absent key", invoked[0]);

        // 3. Returning null from the remapping function must remove the entry.
        Integer removalResult = map.computeIfPresent("KEY", (k, v) -> null);
        assertNull(removalResult);
        assertFalse("Entry should be removed when remapping function returns null", map.containsKey("key"));
        assertNull(map.get("key"));
    }
}
