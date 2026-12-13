package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;

/**
 * Tests for {@link CompactMap#values()}.
 */
public class CompactMap_values_14_STest {

    @Test
    public void testValues() {
        // Arrange: create a CompactMap and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Act: obtain the values collection
        Collection<Integer> values = map.values();

        // Assert: basic properties of the collection
        assertNotNull("values() should never return null", values);
        assertEquals("Collection size should match map size", 3, values.size());
        // contains the expected values (order is not guaranteed)
        assertThat(values, Matchers.containsInAnyOrder(1, 2, 3));

        // Mutate the map and verify the collection reflects the change
        map.remove("b");
        assertEquals("After removing an entry from the map, collection size should shrink", 2, values.size());
        assertThat(values, Matchers.containsInAnyOrder(1, 3));

        // Mutate the collection and verify the map reflects the change
        boolean removed = values.remove(1);
        assertTrue("Removing a value via the collection should succeed", removed);
        assertEquals("Map size should shrink after removal via collection", 1, map.size());
        assertFalse("Map should no longer contain the removed key", map.containsKey("a"));
        assertThat(values, Matchers.containsInAnyOrder(3));

        // Adding via the collection is not supported for typical Map implementations;
        // ensure that an UnsupportedOperationException is thrown if attempted.
        try {
            values.add(99);
            fail("Adding directly to the values collection should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
