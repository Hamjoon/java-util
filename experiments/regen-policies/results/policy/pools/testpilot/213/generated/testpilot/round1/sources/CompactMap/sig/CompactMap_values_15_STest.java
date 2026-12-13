package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;
import java.util.Iterator;

public class CompactMap_values_15_STest {

    @Test
    public void testValues() {
        // Arrange: create a CompactMap and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Act: obtain the values view
        Collection<Integer> values = map.values();

        // Assert: basic properties of the values collection
        assertNotNull("values() should not return null", values);
        assertEquals("values collection size should match map size", 3, values.size());
        assertThat("values collection should contain all map values (any order)",
                values, Matchers.containsInAnyOrder(1, 2, 3));

        // Assert: the collection is backed by the map – removing via iterator updates the map
        Iterator<Integer> it = values.iterator();
        assertTrue("Iterator should have at least one element", it.hasNext());
        Integer removedValue = it.next();
        it.remove(); // remove the entry corresponding to the removed value

        assertEquals("Map size should decrease after removal via values iterator", 2, map.size());
        assertEquals("Values collection size should decrease after removal", 2, values.size());
        assertFalse("Map should no longer contain the removed value", map.containsValue(removedValue));
        assertFalse("Values collection should no longer contain the removed value", values.contains(removedValue));

        // Assert: adding to the values view is not supported
        try {
            values.add(99);
            fail("Adding to the values collection should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }

        // Assert: clearing the values view clears the map
        values.clear();
        assertTrue("Map should be empty after clearing values view", map.isEmpty());
        assertTrue("Values collection should be empty after clear()", values.isEmpty());
    }
}
