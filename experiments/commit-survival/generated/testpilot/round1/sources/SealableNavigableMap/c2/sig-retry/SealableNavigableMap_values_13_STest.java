package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;

/**
 * Tests for {@link SealableNavigableMap#values()}.
 */
public class SealableNavigableMap_values_13_STest {

    @Test
    public void testValues() {
        // Create a mutable SealableNavigableMap and populate it.
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<String, Integer>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Obtain the values collection.
        Collection<Integer> values = map.values();

        // The collection should reflect the map's current contents in key order.
        assertThat(values, Matchers.contains(1, 2, 3));

        // Adding a new entry to the map must be reflected in the values view.
        map.put("d", 4);
        assertThat(values, Matchers.contains(1, 2, 3, 4));

        // Removing an entry from the map must be reflected in the values view.
        map.remove("b");
        assertThat(values, Matchers.contains(1, 3, 4));

        // Seal the map – after this the values view must become unmodifiable.
        // The seal operation is defined in the Sealable interface that the map implements.
        ((Sealable) map).seal();

        // Any attempt to modify the collection should throw UnsupportedOperationException.
        try {
            values.remove(1);
            fail("Expected UnsupportedOperationException when removing from a sealed map's values view");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            values.clear();
            fail("Expected UnsupportedOperationException when clearing a sealed map's values view");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // The collection must still reflect the current map contents.
        assertThat(values, Matchers.contains(1, 3, 4));
    }
}
