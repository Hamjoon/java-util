package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.function.BiFunction;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_replaceAll_23_SDTest {

    @Test
    public void testReplaceAll() {
        // Arrange: create a case‑insensitive map with mixed‑case keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("two", 2);
        map.put("THREE", 3);

        // Capture the keys that the BiFunction receives
        Set<String> observedKeys = new HashSet<>();

        BiFunction<String, Integer, Integer> addTen = (k, v) -> {
            // The function should receive the original key (preserving case)
            observedKeys.add(k);
            return v + 10;
        };

        // Act: replace all values using the BiFunction
        map.replaceAll(addTen);

        // Assert: the function saw each original key exactly once
        assertEquals("Function should have been called for each distinct key",
                Set.of("One", "two", "THREE"), observedKeys);

        // Assert: values have been replaced correctly
        assertEquals(Integer.valueOf(11), map.get("One"));
        assertEquals(Integer.valueOf(12), map.get("two"));
        assertEquals(Integer.valueOf(13), map.get("THREE"));

        // Because the map is case‑insensitive, look‑ups with different casings must work
        assertEquals(Integer.valueOf(11), map.get("ONE"));
        assertEquals(Integer.valueOf(12), map.get("TWO"));
        assertEquals(Integer.valueOf(13), map.get("three"));

        // The size of the map must remain unchanged
        assertEquals(3, map.size());
    }
}
