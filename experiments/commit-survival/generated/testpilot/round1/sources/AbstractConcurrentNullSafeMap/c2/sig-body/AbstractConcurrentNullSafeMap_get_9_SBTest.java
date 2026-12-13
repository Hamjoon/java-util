package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#get(Object)}.
 */
public class AbstractConcurrentNullSafeMap_get_9_SBTest {

    /**
     * Verifies that {@code get(Object)} correctly returns values for
     * <ul>
     *   <li>normal (non‑null) keys and values</li>
     *   <li>null keys</li>
     *   <li>null values</li>
     *   <li>missing keys</li>
     * </ul>
     * The test also ensures that the internal null‑masking logic does not leak
     * the placeholder objects.
     */
    @Test
    public void testGet() {
        // concrete map implementation for testing
        class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
            TestMap() {
                super(new ConcurrentHashMap<>());
            }
        }

        TestMap map = new TestMap();

        // 1. normal key/value
        map.put("A", "alpha");
        assertEquals("alpha", map.get("A"));

        // 2. null key with non‑null value
        map.put(null, "nullKey");
        assertEquals("nullKey", map.get(null));

        // 3. non‑null key with null value
        map.put("B", null);
        assertNull("Value for key 'B' should be null", map.get("B"));

        // 4. null key with null value
        map.put(null, null);
        assertNull("Value for null key should be null after overwriting", map.get(null));

        // 5. missing key returns null
        assertNull("Missing key should return null", map.get("missing"));
    }
}
