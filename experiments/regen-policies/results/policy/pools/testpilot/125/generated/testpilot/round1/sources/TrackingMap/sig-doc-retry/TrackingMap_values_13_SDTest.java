package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Arrays;
import java.util.Iterator;
import java.util.HashMap;

public class TrackingMap_values_13_SDTest {

    @Test
    public void testValues() {
        // Create a TrackingMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Obtain the values view
        Collection<Integer> values = map.values();

        // Basic size and content checks
        assertEquals("Initial size of values collection should be 3", 3, values.size());
        assertTrue("Values collection should contain all inserted values",
                values.containsAll(Arrays.asList(1, 2, 3)));

        // Verify that the collection is backed by the map (adding to map reflects in values)
        map.put("d", 4);
        assertEquals("Values collection should reflect new entry in map", 4, values.size());
        assertTrue("Values collection should contain the newly added value", values.contains(4));

        // Verify that removing via the collection removes the entry from the map
        boolean removed = values.remove(2);
        assertTrue("Removing a value via the collection should succeed", removed);
        assertFalse("Map should no longer contain the key associated with removed value", map.containsKey("b"));
        assertEquals("Map size should be reduced after removal through values view", 3, map.size());
        assertEquals("Values collection size should match map size after removal", 3, values.size());

        // Verify that iterator.remove() also removes the underlying entry
        Iterator<Integer> it = values.iterator();
        while (it.hasNext()) {
            Integer v = it.next();
            if (v.equals(3)) {
                it.remove();
                break;
            }
        }
        assertFalse("Map should no longer contain key 'c' after iterator.remove()", map.containsKey("c"));
        assertEquals("Map size should be 2 after iterator removal", 2, map.size());
        assertEquals("Values collection size should be 2 after iterator removal", 2, values.size());

        // The values view should be unmodifiable for add operations
        try {
            values.add(99);
            fail("Adding to the values collection should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
