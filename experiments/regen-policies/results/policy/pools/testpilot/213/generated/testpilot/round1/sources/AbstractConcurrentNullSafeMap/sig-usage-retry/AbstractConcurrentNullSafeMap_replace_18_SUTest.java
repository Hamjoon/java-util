package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code replace(K key, V value)} method of {@link AbstractConcurrentNullSafeMap}.
 * The test verifies:
 * <ul>
 *   <li>Replacing an existing mapping returns the previous value and updates the map.</li>
 *   <li>Replacing a non‑existent key returns {@code null} and does not create a new entry.</li>
 *   <li>The map correctly handles {@code null} values (null‑safe behavior).</li>
 * </ul>
 */
public class AbstractConcurrentNullSafeMap_replace_18_SUTest {

    @Test
    public void testReplace() {
        // Create a concrete instance of the abstract class.
        // The constructor requires a backing ConcurrentMap, so we supply a ConcurrentHashMap.
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<String, Integer>()) {};

        // 1. Normal replace on an existing key
        map.put("alpha", 10);
        Integer previous = map.replace("alpha", 20);
        assertEquals("replace should return the previous value", Integer.valueOf(10), previous);
        assertEquals("value should be updated to the new one", Integer.valueOf(20), map.get("alpha"));

        // 2. Replace on a missing key – should return null and not create the entry
        Integer missingPrev = map.replace("beta", 30);
        assertNull("replace on absent key must return null", missingPrev);
        assertNull("no entry should be created for absent key", map.get("beta"));

        // 3. Replace when the current value is null (null‑safe behavior)
        map.put("gamma", null);
        Integer nullPrev = map.replace("gamma", 40);
        assertNull("previous value was null, so replace should return null", nullPrev);
        assertEquals("value should be updated from null to the new value", Integer.valueOf(40), map.get("gamma"));

        // 4. Verify that the map still behaves as a ConcurrentMap for other operations
        // (e.g., putIfAbsent should not overwrite an existing mapping)
        map.putIfAbsent("alpha", 99);
        assertEquals("putIfAbsent must not overwrite existing mapping", Integer.valueOf(20), map.get("alpha"));
    }
}
