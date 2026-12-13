package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Tests for {@link CaseInsensitiveMap#replaceAll(java.util.function.BiFunction)}.
 */
public class CaseInsensitiveMap_replaceAll_23_SBDTest {

    @Test
    public void testReplaceAll() {
        // Arrange: create a case‑insensitive map with mixed‑case keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Foo", 1);
        map.put("bAr", 2);
        map.put("BAZ", 3);

        // Capture the keys that the BiFunction receives
        List<String> observedKeys = new ArrayList<>();

        // Act: replace all values using a BiFunction that records the key and adds the key length to the value
        BiFunction<String, Integer, Integer> replacer = (k, v) -> {
            observedKeys.add(k);               // should be the original key, not a normalized version
            return v + k.length();             // new value = old value + length of the original key
        };
        map.replaceAll(replacer);

        // Assert: the map values have been updated correctly
        assertEquals(Integer.valueOf(4), map.get("foo")); // 1 + 3
        assertEquals(Integer.valueOf(5), map.get("BAR")); // 2 + 3
        assertEquals(Integer.valueOf(6), map.get("baz")); // 3 + 3

        // The map must still be case‑insensitive for look‑ups
        assertEquals(Integer.valueOf(4), map.get("FOO"));
        assertEquals(Integer.valueOf(5), map.get("Bar"));
        assertEquals(Integer.valueOf(6), map.get("BaZ"));

        // Verify that the BiFunction received the original keys in their original case
        assertThat(observedKeys, Matchers.containsInAnyOrder("Foo", "bAr", "BAZ"));
        // Ensure no internal CaseInsensitiveString instances leaked into the observed keys
        observedKeys.forEach(k -> assertFalse("Key should not be a CaseInsensitiveString",
                k instanceof com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveString));
    }
}
