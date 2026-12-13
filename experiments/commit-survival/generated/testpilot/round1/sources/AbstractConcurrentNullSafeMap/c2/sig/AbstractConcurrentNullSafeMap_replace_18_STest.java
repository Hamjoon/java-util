package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNullSafeHashMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code replace(K key, V value)} method of {@link AbstractConcurrentNullSafeMap}.
 * The test covers:
 * <ul>
 *   <li>Replacing an existing entry returns the previous value and updates the map.</li>
 *   <li>Replacing a non‑existent key returns {@code null} and does not add a new entry.</li>
 *   <li>Replacing an existing entry with {@code null} stores a null‑safe sentinel and {@code get}
 *       returns {@code null}.</li>
 * </ul>
 */
public class AbstractConcurrentNullSafeMap_replace_18_STest {

    @Test
    public void testReplace() {
        // Create a concrete null‑safe concurrent map.
        ConcurrentNullSafeHashMap<String, String> map = new ConcurrentNullSafeHashMap<>();

        // 1. Normal replace on an existing key.
        map.put("key1", "oldValue");
        String previous = map.replace("key1", "newValue");
        assertThat("replace should return the previous value", previous, Matchers.is("oldValue"));
        assertThat("value should be updated to the new value", map.get("key1"), Matchers.is("newValue"));

        // 2. Replace on a missing key – should return null and not create the entry.
        String missingPrev = map.replace("missingKey", "someValue");
        assertThat("replace on absent key should return null", missingPrev, Matchers.nullValue());
        assertThat("absent key should still be missing", map.containsKey("missingKey"), Matchers.is(false));

        // 3. Replace with a null value – the map is null‑safe, so a null is stored as a sentinel.
        map.put("key2", "initial");
        String prevForNull = map.replace("key2", null);
        assertThat("replace should return the previous non‑null value", prevForNull, Matchers.is("initial"));
        assertThat("after replacing with null, get should return null", map.get("key2"), Matchers.nullValue());

        // Verify that the internal size reflects the three distinct keys (key1, key2, and no entry for missingKey).
        assertThat("map size should be 2 after the operations", map.size(), Matchers.is(2));
    }
}
