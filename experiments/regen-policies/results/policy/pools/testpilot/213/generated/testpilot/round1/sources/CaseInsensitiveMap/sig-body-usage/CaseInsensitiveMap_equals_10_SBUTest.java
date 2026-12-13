package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link CaseInsensitiveMap#equals(Object)} implementation.
 */
public class CaseInsensitiveMap_equals_10_SBUTest {

    @Test
    public void testEquals() {
        // Create a case‑insensitive map with two entries.
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("Key", 1);
        ciMap.put("Another", 2);

        // 1. Equality with another map that has identical keys (same case) and values.
        Map<String, Integer> sameCaseMap = new HashMap<>();
        sameCaseMap.put("Key", 1);
        sameCaseMap.put("Another", 2);
        assertTrue("Maps with identical case and values should be equal", ciMap.equals(sameCaseMap));

        // 2. Equality with a map that uses different key case – should still be equal.
        Map<String, Integer> diffCaseMap = new HashMap<>();
        diffCaseMap.put("key", 1);          // lower‑case key
        diffCaseMap.put("another", 2);     // lower‑case key
        assertTrue("CaseInsensitiveMap should ignore key case when comparing", ciMap.equals(diffCaseMap));

        // 3. Inequality when a value differs.
        Map<String, Integer> diffValueMap = new HashMap<>();
        diffValueMap.put("Key", 99);       // different value
        diffValueMap.put("Another", 2);
        assertFalse("Maps with a differing value must not be equal", ciMap.equals(diffValueMap));

        // 4. Inequality when the other map has an extra entry.
        Map<String, Integer> extraEntryMap = new HashMap<>(sameCaseMap);
        extraEntryMap.put("Extra", 3);
        assertFalse("Maps of different size must not be equal", ciMap.equals(extraEntryMap));

        // 5. Inequality when the other object is not a Map.
        assertFalse("A non‑Map object must not be considered equal", ciMap.equals("not a map"));

        // 6. Reflexivity – a map must equal itself.
        assertTrue("A map must be equal to itself", ciMap.equals(ciMap));

        // 7. Equality when both maps contain a null value.
        ciMap.put("NullKey", null);
        Map<String, Integer> nullValueMap = new HashMap<>(sameCaseMap);
        nullValueMap.put("NullKey", null);
        assertTrue("Maps containing identical null values should be equal", ciMap.equals(nullValueMap));
    }
}
