package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Iterator;
import java.util.HashMap;

public class TrackingMap_values_13_STest {

    @Test
    public void testValues() {
        // Create a TrackingMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("a", 1);
        map.put("b", 2);

        // Obtain the values collection
        Collection<Integer> values = map.values();

        // Verify size and contents
        assertEquals("Initial size should be 2", 2, values.size());
        assertTrue("Values should contain 1", values.contains(1));
        assertTrue("Values should contain 2", values.contains(2));

        // Removing an element via the collection should affect the map
        assertTrue("Removal of 1 should succeed", values.remove(1));
        assertFalse("Map should no longer contain key 'a'", map.containsKey("a"));
        assertEquals("Map size should now be 1", 1, map.size());
        assertFalse("Values collection should no longer contain 1", values.contains(1));

        // Adding via the values collection is not supported
        try {
            values.add(3);
            fail("Adding to values collection should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Add another entry and test iterator remove
        map.put("c", 3);
        Collection<Integer> values2 = map.values();
        Iterator<Integer> it = values2.iterator();
        while (it.hasNext()) {
            Integer v = it.next();
            if (v.equals(2)) {
                it.remove(); // should remove the entry with key "b"
            }
        }
        assertFalse("Map should no longer contain key 'b' after iterator remove", map.containsKey("b"));
        assertEquals("Map size should be 1 after iterator removal", 1, map.size());

        // Verify that the values collection reflects subsequent map changes
        map.put("d", 4);
        assertTrue("Values collection should reflect newly added value 4", values2.contains(4));
        assertEquals("Values collection size should be 2 after adding 'd'", 2, values2.size());
    }
}
