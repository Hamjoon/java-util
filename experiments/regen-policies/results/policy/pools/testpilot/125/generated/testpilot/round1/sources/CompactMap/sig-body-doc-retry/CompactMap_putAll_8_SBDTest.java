package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code putAll} method of {@link CompactMap}.
 * The test covers:
 * <ul>
 *   <li>Null argument handling (should throw NullPointerException)</li>
 *   <li>Empty source map (no change to the target map)</li>
 *   <li>Normal copy of entries</li>
 *   <li>Automatic transition from compact storage to regular map storage when the
 *       resulting size exceeds the configured compact size.</li>
 * </ul>
 */
public class CompactMap_putAll_8_SBDTest {

    @Test
    public void testPutAll() {
        // 1. Verify that a null argument causes NPE.
        CompactMap<Integer, String> map = new CompactMap<Integer, String>(2);
        try {
            map.putAll(null);
            fail("Expected NullPointerException when passing null to putAll");
        } catch (NullPointerException ignored) {
            // expected
        }

        // 2. Verify that putting an empty map leaves the CompactMap unchanged.
        Map<Integer, String> empty = new HashMap<>();
        map.putAll(empty);
        assertTrue("Map should still be empty after putAll with empty map", map.isEmpty());

        // 3. Normal putAll – size does not exceed compactSize, so the map stays in compact mode.
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "one");
        source.put(2, "two");
        map.putAll(source);
        assertEquals("Map should contain exactly 2 entries after putAll", 2, map.size());
        assertEquals("Value for key 1 should be 'one'", "one", map.get(1));
        assertEquals("Value for key 2 should be 'two'", "two", map.get(2));

        // 4. Adding more entries via putAll that exceeds the compactSize should trigger a transition.
        //    The CompactMap should still contain all entries after the transition.
        Map<Integer, String> extra = new HashMap<>();
        extra.put(3, "three");
        extra.put(4, "four"); // Adding two more entries makes total size 4 (> compactSize 2)
        map.putAll(extra);

        // After transition, size must reflect all entries.
        assertEquals("Map should contain 4 entries after exceeding compactSize", 4, map.size());
        assertEquals("Value for key 3 should be 'three'", "three", map.get(3));
        assertEquals("Value for key 4 should be 'four'", "four", map.get(4));

        // Verify that the original entries are still present.
        assertEquals("Value for key 1 should still be 'one'", "one", map.get(1));
        assertEquals("Value for key 2 should still be 'two'", "two", map.get(2));
    }
}
