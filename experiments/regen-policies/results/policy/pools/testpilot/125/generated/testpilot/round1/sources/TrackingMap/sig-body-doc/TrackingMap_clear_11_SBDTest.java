package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@code clear()} method of {@link TrackingMap}.
 * The test verifies that:
 * <ul>
 *   <li>All entries are removed from the underlying map.</li>
 *   <li>The set of accessed (read) keys is also cleared.</li>
 * </ul>
 */
public class TrackingMap_clear_11_SBDTest {

    @Test
    public void testClear() {
        // Arrange: create a TrackingMap with a few entries
        Map<String, Integer> backing = new HashMap<>();
        backing.put("one", 1);
        backing.put("two", 2);
        backing.put("three", 3);
        TrackingMap<String, Integer> map = new TrackingMap<>(backing);

        // Act: read a couple of keys to populate the read‑keys set
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // Verify that the read‑keys set contains the accessed keys
        Set<String> readKeysBeforeClear = map.getReadKeys();
        assertTrue("Read keys should contain 'one'", readKeysBeforeClear.contains("one"));
        assertTrue("Read keys should contain 'two'", readKeysBeforeClear.contains("two"));
        assertEquals("Read keys size should be 2 before clear", 2, readKeysBeforeClear.size());

        // Act: clear the map
        map.clear();

        // Assert: the map should be empty
        assertTrue("Map should be empty after clear", map.isEmpty());

        // Assert: the read‑keys set should also be empty
        Set<String> readKeysAfterClear = map.getReadKeys();
        assertTrue("Read keys should be empty after clear", readKeysAfterClear.isEmpty());
    }
}
