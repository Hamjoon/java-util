package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#keySet()}.
 */
public class ConcurrentNavigableMapNullSafe_keySet_27_SBTest {

    @Test
    public void testKeySet() {
        // ----- arrange -------------------------------------------------------
        // underlying concurrent navigable map
        ConcurrentSkipListMap<Integer, String> underlying = new ConcurrentSkipListMap<>();
        underlying.put(1, "a");
        underlying.put(3, "c");
        underlying.put(2, "b");

        // wrap it with the null‑safe implementation
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<Integer, String>(underlying);

        // ----- act -----------------------------------------------------------
        NavigableSet<Integer> keySet = map.keySet();

        // ----- assert --------------------------------------------------------
        // basic properties
        assertNotNull("keySet must not be null", keySet);
        assertEquals("keySet size must match map size", 3, keySet.size());
        assertTrue("keySet must contain 1", keySet.contains(1));
        assertTrue("keySet must contain 2", keySet.contains(2));
        assertTrue("keySet must contain 3", keySet.contains(3));

        // navigable behaviour
        assertEquals("first key should be 1", Integer.valueOf(1), keySet.first());
        assertEquals("last key should be 3", Integer.valueOf(3), keySet.last());
        assertEquals("lower(2) should be 1", Integer.valueOf(1), keySet.lower(2));
        assertEquals("higher(2) should be 3", Integer.valueOf(3), keySet.higher(2));
        assertEquals("floor(2) should be 2", Integer.valueOf(2), keySet.floor(2));
        assertEquals("ceiling(2) should be 2", Integer.valueOf(2), keySet.ceiling(2));

        // removal via the keySet must affect the underlying map
        assertTrue("remove(2) should succeed", keySet.remove(2));
        assertFalse("keySet must no longer contain 2", keySet.contains(2));
        assertFalse("underlying map must no longer contain 2", underlying.containsKey(2));

        // addition to the underlying map must be reflected in the keySet
        underlying.put(4, "d");
        assertTrue("keySet must reflect newly added key 4", keySet.contains(4));
        assertEquals("keySet size must now be 3 (1,3,4)", 3, keySet.size());

        // the returned set should be a wrapper, not the original set instance
        assertNotSame("keySet should be a wrapper, not the original set",
                underlying.keySet(), keySet);

        // null handling – should simply return false, not throw NPE
        assertFalse("keySet.contains(null) must be false", keySet.contains(null));
    }
}
