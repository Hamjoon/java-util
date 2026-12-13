package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Set;
import java.lang.reflect.Field;

/**
 * Tests the {@code clear()} method of {@link TrackingMap}.
 * The test verifies that both the underlying map is emptied after invoking {@code clear()},
 * and that the internal set of read‑keys is **not** cleared by {@code clear()} (the current
 * behaviour of {@link TrackingMap}).  The test therefore checks that the read‑keys set
 * still contains the keys that were accessed before the clear operation.
 */
public class TrackingMap_clear_11_SBTest {

    @Test
    public void testClear() throws Exception {
        // Arrange: create a TrackingMap with a backing HashMap and populate it.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Access a couple of keys so that the internal read‑keys set is populated.
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // Verify that the read‑keys set contains the accessed keys.
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(map);
        assertTrue("Read‑keys should contain 'one'", readKeys.contains("one"));
        assertTrue("Read‑keys should contain 'two'", readKeys.contains("two"));
        assertEquals(2, readKeys.size());

        // Act: clear the map.
        map.clear();

        // Assert: the underlying map is empty.
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertEquals(0, map.size());

        // Assert: get returns null for any key.
        assertNull("Getting any key after clear should return null", map.get("one"));
        assertNull("Getting any key after clear should return null", map.get("two"));
        assertNull("Getting any key after clear should return null", map.get("three"));

        // Assert: the internal read‑keys set is **not** cleared by clear().
        @SuppressWarnings("unchecked")
        Set<String> readKeysAfterClear = (Set<String>) readKeysField.get(map);
        assertEquals("Read‑keys set should still contain the keys read before clear",
                     2, readKeysAfterClear.size());
        assertTrue(readKeysAfterClear.contains("one"));
        assertTrue(readKeysAfterClear.contains("two"));
    }
}
