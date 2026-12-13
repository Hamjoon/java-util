package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.BiFunction;

public class CaseInsensitiveMap_compute_16_STest {

    @Test
    public void testCompute() {
        // Create a case‑insensitive map and populate it with a single entry.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);

        // 1️⃣ Compute on an existing key using a different case.
        // The remapping function should receive the current value (1) and return 11.
        Integer resultExisting = map.compute("ONE", (k, v) -> v + 10);
        assertEquals("Compute should return the new value for an existing key", Integer.valueOf(11), resultExisting);
        assertEquals("Value stored under a different case of the same key must be updated", Integer.valueOf(11), map.get("one"));

        // 2️⃣ Compute on a missing key. The old value is null, the function creates a new entry.
        Integer resultMissing = map.compute("Two", (k, v) -> (v == null ? 2 : v));
        assertEquals("Compute should return the newly created value for a missing key", Integer.valueOf(2), resultMissing);
        assertTrue("Map must now contain the previously missing key (case‑insensitive)", map.containsKey("tWo"));
        assertEquals("Stored value for the newly added key must be correct", Integer.valueOf(2), map.get("TWO"));

        // 3️⃣ Compute that returns null should remove the entry.
        Integer resultRemoval = map.compute("One", (k, v) -> null);
        assertNull("Compute must return null when the remapping function returns null", resultRemoval);
        assertFalse("Key must be removed after compute returns null", map.containsKey("ONE"));
        assertFalse("Key must be removed irrespective of case", map.containsKey("one"));
    }
}
