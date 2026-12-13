package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;

import java.util.NavigableMap;

/**
 * Tests for {@link SealableNavigableMap#tailMap(Object, boolean)}.
 */
public class SealableNavigableMap_tailMap_33_STest {

    @SuppressWarnings({ "rawtypes", "unchecked" })
    @Test
    public void testTailMap() {
        // -----------------------------------------------------------------
        // 1. Build a mutable SealableNavigableMap with a known ordering.
        // -----------------------------------------------------------------
        SealableNavigableMap map = new SealableNavigableMap();
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        map.put(4, "d");

        // -----------------------------------------------------------------
        // 2. Inclusive tailMap – should contain the fromKey and all higher keys.
        // -----------------------------------------------------------------
        NavigableMap<Integer, String> inclusive = map.tailMap(2, true);
        assertEquals("Inclusive view should have three entries", 3, inclusive.size());
        assertTrue("Inclusive view must contain key 2", inclusive.containsKey(2));
        assertTrue("Inclusive view must contain key 3", inclusive.containsKey(3));
        assertTrue("Inclusive view must contain key 4", inclusive.containsKey(4));
        assertFalse("Inclusive view must NOT contain key 1", inclusive.containsKey(1));
        assertEquals("First key of inclusive view must be 2", Integer.valueOf(2), inclusive.firstKey());

        // -----------------------------------------------------------------
        // 3. Exclusive tailMap – should contain only keys greater than fromKey.
        // -----------------------------------------------------------------
        NavigableMap<Integer, String> exclusive = map.tailMap(2, false);
        assertEquals("Exclusive view should have two entries", 2, exclusive.size());
        assertFalse("Exclusive view must NOT contain key 2", exclusive.containsKey(2));
        assertTrue("Exclusive view must contain key 3", exclusive.containsKey(3));
        assertTrue("Exclusive view must contain key 4", exclusive.containsKey(4));
        assertEquals("First key of exclusive view must be 3", Integer.valueOf(3), exclusive.firstKey());

        // -----------------------------------------------------------------
        // 4. Mutating the view must affect the backing map.
        // -----------------------------------------------------------------
        exclusive.remove(3);
        assertFalse("Key 3 should be removed from the backing map", map.containsKey(3));
        assertEquals("Backing map size should now be 3", 3, map.size());
        assertEquals("Inclusive view must reflect removal (size 2 now)", 2, inclusive.size());

        // -----------------------------------------------------------------
        // 5. After sealing the backing map, the view must become unmodifiable.
        // -----------------------------------------------------------------
        // The raw SealableNavigableMap provides a seal() method.
        map.seal();

        // The view returned before sealing should now throw on any mutating operation.
        try {
            inclusive.put(5, "e");
            fail("Expected UnsupportedOperationException after sealing");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            exclusive.clear();
            fail("Expected UnsupportedOperationException after sealing");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // -----------------------------------------------------------------
        // 6. The view must still provide correct read‑only data.
        // -----------------------------------------------------------------
        MatcherAssert.assertThat(inclusive.keySet(), contains(2, 4));
        MatcherAssert.assertThat(exclusive.keySet(), is(empty()));
    }
}
