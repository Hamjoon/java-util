package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests the {@code remove(Object key, Object value)} method of
 * {@link AbstractConcurrentNullSafeMap}. The test verifies that:
 * <ul>
 *   <li>Removal succeeds when both key and value match (including {@code null} keys/values).</li>
 *   <li>Removal fails when the value does not match the current mapping.</li>
 *   <li>The map state reflects the removal operation.</li>
 * </ul>
 */
public class AbstractConcurrentNullSafeMap_remove_16_SBUTest {

    /**
     * A minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that simply uses a {@link ConcurrentHashMap} as its backing store.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
        public TestMap() {
            // The abstract class requires a ConcurrentMap to be supplied via its constructor.
            super((ConcurrentMap<String, String>) new ConcurrentHashMap<String, String>());
        }
    }

    @Test
    public void testRemove() {
        // --------------------------------------------------------------------
        // Setup a map with normal, null‑key and null‑value entries.
        // --------------------------------------------------------------------
        AbstractConcurrentNullSafeMap<String, String> map = new TestMap();

        // normal entry
        map.put("key", "value");
        // entry with a null key
        map.put(null, "nullKey");
        // entry with a null value
        map.put("nullValue", null);

        // --------------------------------------------------------------------
        // 1. Successful removal of a normal key/value pair.
        // --------------------------------------------------------------------
        boolean removedNormal = map.remove("key", "value");
        assertTrue("remove should return true for matching key/value", removedNormal);
        assertFalse("key should no longer be present after removal", map.containsKey("key"));
        assertNull("value for removed key must be null", map.get("key"));

        // --------------------------------------------------------------------
        // 2. Successful removal when the key is null.
        // --------------------------------------------------------------------
        boolean removedNullKey = map.remove(null, "nullKey");
        assertTrue("remove should return true for matching null key/value", removedNullKey);
        assertFalse("null key should no longer be present after removal", map.containsKey(null));
        assertNull("value for removed null key must be null", map.get(null));

        // --------------------------------------------------------------------
        // 3. Successful removal when the value is null.
        // --------------------------------------------------------------------
        boolean removedNullValue = map.remove("nullValue", null);
        assertTrue("remove should return true for matching key with null value", removedNullValue);
        assertFalse("key with null value should no longer be present after removal", map.containsKey("nullValue"));
        assertNull("value for removed key must be null", map.get("nullValue"));

        // --------------------------------------------------------------------
        // 4. Unsuccessful removal when the value does not match.
        // --------------------------------------------------------------------
        // Re‑insert a known entry.
        map.put("anotherKey", "anotherValue");
        boolean removedWrong = map.remove("anotherKey", "wrongValue");
        assertFalse("remove should return false when the supplied value does not match", removedWrong);
        // The entry must still be present.
        assertTrue("key should still be present after failed removal", map.containsKey("anotherKey"));
        assertEquals("value must remain unchanged after failed removal", "anotherValue", map.get("anotherKey"));
    }
}
