package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableMap;
import java.util.List;
import java.util.ArrayList;

public class SealableNavigableMap_descendingMap_25_STest {

    @Test
    public void testDescendingMap() {
        // Create a mutable SealableNavigableMap and populate it
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");

        // Obtain the descending view
        NavigableMap<Integer, String> descending = map.descendingMap();

        // Verify that the keys are iterated in reverse order
        List<Integer> keys = new ArrayList<>(descending.keySet());
        assertThat(keys, Matchers.contains(3, 2, 1));

        // Verify that values are correctly accessible through the view
        assertEquals("b", descending.get(2));

        // Modifications through the descending view must affect the original map
        descending.put(4, "d");
        assertTrue(map.containsKey(4));
        assertEquals("d", map.get(4));

        // Seal the original map – the descending view should become unmodifiable as well
        map.seal();

        // Obtain a new descending view after sealing
        NavigableMap<Integer, String> sealedDescending = map.descendingMap();

        // Attempting to modify the sealed view must throw UnsupportedOperationException
        try {
            sealedDescending.put(5, "e");
            fail("Expected UnsupportedOperationException when modifying a sealed descending map");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // The sealed view must still reflect the current contents in reverse order
        List<Integer> sealedKeys = new ArrayList<>(sealedDescending.keySet());
        assertThat(sealedKeys, Matchers.contains(4, 3, 2, 1));
    }
}
