package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableMap;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * Tests for {@link SealableNavigableMap#headMap(Object)}.
 */
public class SealableNavigableMap_headMap_30_STest {

    @Test
    public void testHeadMap() {
        // -----------------------------------------------------------------
        // 1. Build a mutable SealableNavigableMap and populate it.
        // -----------------------------------------------------------------
        NavigableMap<Integer, String> backing = new TreeMap<>();
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>(backing);
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");

        // -----------------------------------------------------------------
        // 2. Obtain a headMap view (keys < 3) and verify its contents.
        // -----------------------------------------------------------------
        SortedMap<Integer, String> head = map.headMap(3);
        assertEquals("headMap should contain two entries", 2, head.size());
        assertTrue("headMap should contain key 1", head.containsKey(1));
        assertTrue("headMap should contain key 2", head.containsKey(2));
        assertFalse("headMap should not contain key 3", head.containsKey(3));
        assertEquals("value for key 1", "a", head.get(1));
        assertEquals("value for key 2", "b", head.get(2));

        // -----------------------------------------------------------------
        // 3. Mutate the headMap and verify the changes are reflected in the
        //    original map (since the map is still mutable).
        // -----------------------------------------------------------------
        head.put(0, "z");               // add a new entry via the view
        assertTrue("original map should see new key 0", map.containsKey(0));
        assertEquals("value for new key 0", "z", map.get(0));

        head.remove(1);                 // remove an entry via the view
        assertFalse("original map should no longer contain key 1", map.containsKey(1));

        // -----------------------------------------------------------------
        // 4. Seal the original map. After sealing, any attempt to modify the
        //    headMap must throw UnsupportedOperationException.
        // -----------------------------------------------------------------
        ((Sealable) map).seal();        // make the map immutable

        // The view returned before sealing should now be immutable as well.
        try {
            head.put(4, "d");
            fail("Expected UnsupportedOperationException when putting into a sealed headMap");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        try {
            head.remove(0);
            fail("Expected UnsupportedOperationException when removing from a sealed headMap");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // -----------------------------------------------------------------
        // 5. Verify that the sealed map still reports the correct contents.
        // -----------------------------------------------------------------
        assertEquals("Sealed map should still contain key 0", "z", map.get(0));
        assertFalse("Sealed map should not contain key 1 (removed earlier)", map.containsKey(1));
        assertEquals("Sealed map should still contain key 2", "b", map.get(2));
        assertEquals("Sealed map should still contain key 3", "c", map.get(3));
    }
}
