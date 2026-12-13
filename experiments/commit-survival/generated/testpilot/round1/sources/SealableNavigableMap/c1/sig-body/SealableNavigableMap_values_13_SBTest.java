package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;

/**
 * Tests the {@code values()} method of {@link SealableNavigableMap}.
 */
public class SealableNavigableMap_values_13_SBTest {

    @Test
    public void testValues() {
        // Create a sealable navigable map and populate it.
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>();
        map.put("a", 1);
        map.put("b", 2);

        // Retrieve the values collection.
        Collection<Integer> values = map.values();

        // Verify the collection reflects the map's contents.
        assertEquals("Initial size should be 2", 2, values.size());
        assertThat("Values should contain 1 and 2 (any order)",
                values, Matchers.containsInAnyOrder(1, 2));

        // The collection should be mutable before the map is sealed.
        values.add(3);
        assertEquals("Size after adding should be 3", 3, values.size());
        assertTrue("Collection should contain the newly added element", values.contains(3));

        // Seal the map – further modifications to the values collection must fail.
        map.seal();

        try {
            values.add(4);
            fail("Expected UnsupportedOperationException after sealing the map");
        } catch (UnsupportedOperationException expected) {
            // Expected exception – test passes.
        }
    }
}
