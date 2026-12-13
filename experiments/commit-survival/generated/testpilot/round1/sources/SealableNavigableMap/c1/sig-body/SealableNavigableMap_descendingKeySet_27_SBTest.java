package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Iterator;
import java.util.NavigableSet;
import java.util.TreeMap;

/**
 * Tests for {@link SealableNavigableMap#descendingKeySet()}.
 */
public class SealableNavigableMap_descendingKeySet_27_SBTest {

    @Test
    public void testDescendingKeySet() {
        // --------------------------------------------------------------------
        // 1. Build a SealableNavigableMap and populate it with a known order.
        // --------------------------------------------------------------------
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(new TreeMap<>());
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");

        // --------------------------------------------------------------------
        // 2. Retrieve the descending key set and verify its iteration order.
        // --------------------------------------------------------------------
        NavigableSet<Integer> descending = map.descendingKeySet();
        Iterator<Integer> it = descending.iterator();

        assertTrue("Set should contain at least one element", it.hasNext());
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse("No more elements expected", it.hasNext());

        // --------------------------------------------------------------------
        // 3. Verify that the descending set stays in sync with the map.
        // --------------------------------------------------------------------
        map.put(4, "d");
        assertTrue("New key must appear in the descending set", descending.contains(4));

        Iterator<Integer> it2 = descending.iterator();
        assertEquals("Newest key should be first in descending order", Integer.valueOf(4), it2.next());

        // --------------------------------------------------------------------
        // 4. Seal the map and ensure the returned descending set becomes immutable.
        // --------------------------------------------------------------------
        map.seal();                     // make the map (and its views) read‑only
        NavigableSet<Integer> sealedDesc = map.descendingKeySet();

        // remove() must throw UnsupportedOperationException
        try {
            sealedDesc.remove(1);
            fail("Expected UnsupportedOperationException when removing from a sealed descendingKeySet");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // clear() must also throw UnsupportedOperationException
        try {
            sealedDesc.clear();
            fail("Expected UnsupportedOperationException when clearing a sealed descendingKeySet");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
