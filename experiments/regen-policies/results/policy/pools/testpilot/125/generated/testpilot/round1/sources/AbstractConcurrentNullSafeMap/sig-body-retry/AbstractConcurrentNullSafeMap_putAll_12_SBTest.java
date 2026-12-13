package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code putAll} implementation of {@link AbstractConcurrentNullSafeMap}.
 * The test verifies that:
 * <ul>
 *   <li>All entries from the supplied map are added.</li>
 *   <li>Null keys and null values are handled correctly (they are stored and retrieved).</li>
 *   <li>The resulting map size matches the number of distinct keys supplied.</li>
 * </ul>
 */
public class AbstractConcurrentNullSafeMap_putAll_12_SBTest {

    @Test
    public void testPutAll() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        // The abstract class requires a backing ConcurrentMap to be supplied via its constructor.
        AbstractConcurrentNullSafeMap<String, String> map =
                new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<>()) {};

        // Prepare a source map containing normal, null‑key and null‑value entries.
        Map<String, String> source = new HashMap<>();
        source.put("alpha", "first");
        source.put(null, "nullKey");
        source.put("beta", null);

        // Execute the method under test.
        map.putAll(source);

        // Verify that all entries are present.
        assertEquals("Map should contain three entries", 3, map.size());

        // Normal entry.
        assertTrue("Map should contain key 'alpha'", map.containsKey("alpha"));
        assertEquals("Value for key 'alpha' should be 'first'", "first", map.get("alpha"));

        // Null key entry.
        assertTrue("Map should contain a null key", map.containsKey(null));
        assertEquals("Value for null key should be 'nullKey'", "nullKey", map.get(null));

        // Null value entry.
        assertTrue("Map should contain key 'beta'", map.containsKey("beta"));
        assertNull("Value for key 'beta' should be null", map.get("beta"));
    }
}
