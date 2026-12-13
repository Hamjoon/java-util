package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;
import java.util.Iterator;

/**
 * Tests for {@link SealableNavigableMap#values()}.
 */
public class SealableNavigableMap_values_13_STest {

    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void testValues() {
        // Create a mutable SealableNavigableMap and populate it
        SealableNavigableMap map = new SealableNavigableMap();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Obtain the values collection
        Collection<Integer> values = (Collection<Integer>) map.values();

        // Basic non‑null and size checks
        assertNotNull(values);
        assertEquals(3, values.size());

        // The map is a NavigableMap, so iteration order follows key order (a,b,c)
        assertThat(values, Matchers.contains(1, 2, 3));

        // Adding a new entry should be reflected in the values view
        map.put("d", 4);
        assertTrue(values.contains(4));
        assertEquals(4, values.size());

        // Removing via the values iterator should remove the corresponding entry from the map
        Iterator<Integer> it = values.iterator();
        assertTrue(it.hasNext());
        Integer first = it.next(); // should be 1
        it.remove();                // removes key "a"
        assertEquals(3, values.size());
        assertFalse(values.contains(first));
        assertFalse(map.containsKey("a"));
        assertEquals(3, map.size());

        // Seal the map – after this the values collection must become unmodifiable
        map.seal();

        // Attempting to modify the collection should throw UnsupportedOperationException
        try {
            values.remove(2);
            fail("Expected UnsupportedOperationException when removing from a sealed map's values view");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // The underlying map must also be immutable after sealing
        try {
            map.put("e", 5);
            fail("Expected UnsupportedOperationException when putting into a sealed map");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
