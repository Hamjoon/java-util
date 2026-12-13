package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.SortedMap;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link SealableNavigableMap#tailMap(Object)}.
 */
public class SealableNavigableMap_tailMap_32_STest {

    @Test
    public void testTailMap() {
        // Create a SealableNavigableMap and populate it with a known ordering.
        // Use explicit generic type arguments because the diamond operator cannot be inferred
        // for this class in the current compilation environment.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        map.put(4, "d");

        // Obtain a tail map view starting at key 2 (inclusive).
        SortedMap<Integer, String> tail = map.tailMap(2);

        // The view must contain keys 2,3,4 in natural order.
        assertEquals("Tail map size before mutation", 3, tail.size());
        List<Integer> expectedKeys = new ArrayList<>();
        expectedKeys.add(2);
        expectedKeys.add(3);
        expectedKeys.add(4);
        assertThat("Tail map keys", new ArrayList<>(tail.keySet()), Matchers.contains(expectedKeys.toArray()));

        // Values must match the original map.
        assertEquals("b", tail.get(2));
        assertEquals("c", tail.get(3));
        assertEquals("d", tail.get(4));

        // Changes to the original map must be reflected in the tail view.
        map.put(5, "e");
        assertTrue("Tail view should reflect new key 5", tail.containsKey(5));
        assertEquals("e", tail.get(5));
        assertEquals("Tail map size after adding 5", 4, tail.size());

        // Mutating the tail view must affect the backing map.
        tail.remove(3);
        assertFalse("Original map must no longer contain key 3 after removal via tail view", map.containsKey(3));
        assertFalse("Tail view must no longer contain key 3 after removal", tail.containsKey(3));
        assertEquals("Tail map size after removal", 3, tail.size());

        // Seal the map and verify that the tail view becomes unmodifiable.
        // The seal() method is defined in the Sealable interface; cast to that interface to invoke it.
        ((Sealable) map).seal();

        SortedMap<Integer, String> sealedTail = map.tailMap(2);
        try {
            sealedTail.put(6, "f");
            fail("Expected UnsupportedOperationException when modifying a sealed tail map");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }
    }
}
