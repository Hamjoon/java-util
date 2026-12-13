package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.BiFunction;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Tests for {@link CaseInsensitiveMap#computeIfPresent(Object, java.util.function.BiFunction)}.
 */
public class CaseInsensitiveMap_computeIfPresent_15_SDUTest {

    @Test
    public void testComputeIfPresent() {
        // Prepare a case‑insensitive map with a single entry.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);

        // Capture the key that the remapping function receives.
        AtomicReference<String> receivedKey = new AtomicReference<>();

        // Normal remapping – should add 10 to the existing value.
        BiFunction<String, Integer, Integer> addTen = (k, v) -> {
            receivedKey.set(k);          // remember the key passed to the function
            return v + 10;
        };

        // 1. computeIfPresent with a differently‑cased key should succeed.
        Integer newValue = map.computeIfPresent("kEy", addTen);
        assertEquals(Integer.valueOf(11), newValue);
        // The map now contains the updated value, accessible with any case.
        assertEquals(Integer.valueOf(11), map.get("KEY"));
        // The function must have received the *original* key supplied to computeIfPresent.
        assertEquals("kEy", receivedKey.get());

        // 2. computeIfPresent returning null should remove the entry.
        Integer removed = map.computeIfPresent("KEY", (k, v) -> null);
        assertNull(removed);
        assertFalse("Entry should be removed when remapping function returns null",
                map.containsKey("key"));

        // 3. computeIfPresent on a missing key must return null and leave the map unchanged.
        map.put("Another", 5);
        Integer absentResult = map.computeIfPresent("missing", addTen);
        assertNull(absentResult);
        // Ensure existing entries are untouched.
        assertEquals(Integer.valueOf(5), map.get("another"));
        assertEquals(1, map.size()); // only "Another" should remain
    }
}
