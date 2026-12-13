package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiFunction;

public class CaseInsensitiveMap_computeIfPresent_15_SBDUTest {

    @Test
    public void testComputeIfPresent() {
        // Prepare a case‑insensitive map with a known entry
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);

        // 1. Verify that computeIfPresent is case‑insensitive and that the key passed to the function
        //    is the normalized (lower‑case) version used internally.
        AtomicBoolean called = new AtomicBoolean(false);
        BiFunction<String, Integer, Integer> increment = (k, v) -> {
            called.set(true);
            // The function receives the normalized key ("key"), not the original mixed‑case key.
            assertEquals("key", k);
            assertEquals(Integer.valueOf(1), v);
            return v + 10;
        };

        Integer result = map.computeIfPresent("key", increment);
        assertTrue("Remapping function should have been invoked", called.get());
        assertEquals(Integer.valueOf(11), result);
        // The map must now contain the updated value, accessible with any case variation
        assertEquals(Integer.valueOf(11), map.get("KEY"));
        assertEquals(Integer.valueOf(11), map.get("kEy"));

        // 2. Verify that computeIfPresent does nothing when the key is absent
        called.set(false);
        Integer absentResult = map.computeIfPresent("missing", (k, v) -> {
            called.set(true);
            return 0;
        });
        assertFalse("Remapping function must not be invoked for absent keys", called.get());
        assertNull(absentResult);
        assertNull(map.get("missing"));

        // 3. Verify that returning null from the remapping function removes the entry
        map.put("RemoveMe", 5);
        AtomicBoolean calledRemove = new AtomicBoolean(false);
        Integer nullResult = map.computeIfPresent("removeme", (k, v) -> {
            calledRemove.set(true);
            return null; // signal removal
        });
        assertTrue("Remapping function should have been invoked for existing key", calledRemove.get());
        assertNull(nullResult);
        assertFalse("Entry should be removed when remapping function returns null", map.containsKey("RemoveMe"));
    }
}
