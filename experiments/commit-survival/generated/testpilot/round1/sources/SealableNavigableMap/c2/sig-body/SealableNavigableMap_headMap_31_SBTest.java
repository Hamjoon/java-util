package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.function.Supplier;

/**
 * Tests for {@link SealableNavigableMap#headMap(Object, boolean)}.
 */
public class SealableNavigableMap_headMap_31_SBTest {

    @Test
    public void testHeadMap() {
        // -----------------------------------------------------------------
        // 1. Build a backing TreeMap with a known ordering.
        // -----------------------------------------------------------------
        TreeMap<Integer, String> backing = new TreeMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");
        backing.put(4, "four");

        // -----------------------------------------------------------------
        // 2. Wrap it in a SealableNavigableMap.  The sealedSupplier always
        //    returns false so the map is mutable for the purpose of this test.
        // -----------------------------------------------------------------
        Supplier<Boolean> neverSealed = () -> Boolean.FALSE;
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(backing, neverSealed);

        // -----------------------------------------------------------------
        // 3. headMap with inclusive = true (should contain keys <= 3)
        // -----------------------------------------------------------------
        NavigableMap<Integer, String> inclusiveHead = map.headMap(3, true);
        assertTrue("Result should be a SealableNavigableMap", inclusiveHead instanceof SealableNavigableMap);
        assertEquals("Inclusive headMap should contain three entries", 3, inclusiveHead.size());
        assertTrue("Inclusive headMap must contain key 3", inclusiveHead.containsKey(3));
        assertTrue("Inclusive headMap must contain key 1", inclusiveHead.containsKey(1));
        assertTrue("Inclusive headMap must contain key 2", inclusiveHead.containsKey(2));

        // Mutate the view and verify the change is reflected in the original map.
        inclusiveHead.put(0, "zero");
        assertTrue("Original map must now contain key 0", map.containsKey(0));
        assertEquals("Original map must have size 5 after insertion", 5, map.size());

        // -----------------------------------------------------------------
        // 4. headMap with inclusive = false (should contain keys < 3)
        // -----------------------------------------------------------------
        NavigableMap<Integer, String> exclusiveHead = map.headMap(3, false);
        assertTrue("Result should be a SealableNavigableMap", exclusiveHead instanceof SealableNavigableMap);
        assertEquals("Exclusive headMap should contain two entries", 2, exclusiveHead.size());
        assertFalse("Exclusive headMap must NOT contain key 3", exclusiveHead.containsKey(3));
        assertTrue("Exclusive headMap must contain key 1", exclusiveHead.containsKey(1));
        assertTrue("Exclusive headMap must contain key 2", exclusiveHead.containsKey(2));

        // Mutate the exclusive view and verify the change propagates.
        exclusiveHead.put(-1, "minus one");
        assertTrue("Original map must now contain key -1", map.containsKey(-1));
        assertEquals("Original map must have size 7 after second insertion", 7, map.size());

        // -----------------------------------------------------------------
        // 5. Verify that the original map still respects ordering and contains
        //    all expected keys.
        // -----------------------------------------------------------------
        assertTrue("Original map must contain key 4", map.containsKey(4));
        assertEquals("Original map's first key should be -1", Integer.valueOf(-1), map.firstKey());
        assertEquals("Original map's last key should be 4", Integer.valueOf(4), map.lastKey());
    }
}
