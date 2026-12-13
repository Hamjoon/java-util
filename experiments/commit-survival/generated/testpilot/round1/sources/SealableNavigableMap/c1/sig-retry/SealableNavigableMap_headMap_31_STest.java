package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableMap;

/**
 * Tests for {@link SealableNavigableMap#headMap(Object, boolean)}.
 */
public class SealableNavigableMap_headMap_31_STest {

    @Test
    public void testHeadMap() {
        // Arrange: create a mutable SealableNavigableMap and populate it.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(4, "four");
        map.put(5, "five");

        // Act & Assert: inclusive = true should include the toKey.
        NavigableMap<Integer, String> inclusiveHead = map.headMap(3, true);
        assertEquals("Inclusive headMap should contain three entries", 3, inclusiveHead.size());
        assertTrue("Inclusive headMap should contain key 1", inclusiveHead.containsKey(1));
        assertTrue("Inclusive headMap should contain key 2", inclusiveHead.containsKey(2));
        assertTrue("Inclusive headMap should contain key 3", inclusiveHead.containsKey(3));
        assertFalse("Inclusive headMap should not contain key 4", inclusiveHead.containsKey(4));

        // Act & Assert: inclusive = false should exclude the toKey.
        NavigableMap<Integer, String> exclusiveHead = map.headMap(3, false);
        assertEquals("Exclusive headMap should contain two entries", 2, exclusiveHead.size());
        assertTrue("Exclusive headMap should contain key 1", exclusiveHead.containsKey(1));
        assertTrue("Exclusive headMap should contain key 2", exclusiveHead.containsKey(2));
        assertFalse("Exclusive headMap should not contain key 3", exclusiveHead.containsKey(3));

        // Verify that the view is live: removing an entry from the headMap removes it from the original map.
        exclusiveHead.remove(2);
        assertFalse("Original map should no longer contain key 2 after removal via headMap", map.containsKey(2));
        assertEquals("Original map size should be reduced after removal via headMap", 4, map.size());

        // Verify that adding via the headMap (when allowed) adds to the original map.
        inclusiveHead.put(0, "zero");
        assertTrue("Original map should contain newly added key 0 via inclusive headMap", map.containsKey(0));
        assertEquals("Original map size should reflect the addition", 5, map.size());

        // Edge case: toKey not present in the map.
        NavigableMap<Integer, String> missingKeyHead = map.headMap(6, false);
        assertEquals("headMap with non‑existent toKey should include all existing keys", map.size(), missingKeyHead.size());
        assertTrue("headMap should contain key 5", missingKeyHead.containsKey(5));
    }
}
