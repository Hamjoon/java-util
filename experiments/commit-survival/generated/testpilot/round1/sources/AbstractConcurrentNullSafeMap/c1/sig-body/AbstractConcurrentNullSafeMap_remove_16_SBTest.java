package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code remove(Object key, Object value)} method of
 * {@link AbstractConcurrentNullSafeMap}. The test verifies that:
 * <ul>
 *   <li>Removal succeeds only when both key and value match the stored entry.</li>
 *   <li>Null keys and/or null values are correctly handled via the internal masking logic.</li>
 *   <li>The method returns {@code true} on successful removal and {@code false} otherwise.</li>
 * </ul>
 */
public class AbstractConcurrentNullSafeMap_remove_16_SBTest {

    @Test
    public void testRemove() {
        // Create a concrete instance of the abstract class using a simple ConcurrentHashMap.
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>(
                new ConcurrentHashMap<String, String>()
        ) { /* no additional behaviour needed */ };

        // Populate the map with a variety of entries, including null keys/values.
        map.put("key1", "value1");          // regular entry
        map.put(null, "nullKey");           // null key, non‑null value
        map.put("nullValue", null);          // non‑null key, null value
        map.put(null, null);                 // both key and value are null

        // 1. Successful removal when both key and value match (regular entry).
        assertTrue("Expected removal of matching key/value pair to return true",
                map.remove("key1", "value1"));
        assertFalse("Entry should no longer be present after removal",
                map.containsKey("key1"));

        // 2. Unsuccessful removal when key matches but value does not.
        assertFalse("Removal should fail when value does not match",
                map.remove("nullKey", "wrongValue"));
        assertTrue("Original entry must still be present after failed removal",
                map.containsKey(null));

        // 3. Successful removal of an entry with a null key.
        assertTrue("Removal of entry with null key should succeed when value matches",
                map.remove(null, "nullKey"));
        assertFalse("Entry with null key should be gone after removal",
                map.containsKey(null) && map.get(null) != null); // there is still a null‑null entry

        // 4. Successful removal of an entry with a null value.
        assertTrue("Removal of entry with null value should succeed when key matches",
                map.remove("nullValue", null));
        assertFalse("Entry with null value should be gone after removal",
                map.containsKey("nullValue"));

        // 5. Successful removal of the entry where both key and value are null.
        assertTrue("Removal of entry with both key and value null should succeed",
                map.remove(null, null));
        assertFalse("No entry with null key should remain",
                map.containsKey(null));
    }
}
