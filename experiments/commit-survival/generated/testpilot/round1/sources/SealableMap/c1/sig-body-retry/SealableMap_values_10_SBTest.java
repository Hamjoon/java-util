package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Arrays;

public class SealableMap_values_10_SBTest {

    @Test
    public void testValues() {
        // Create a SealableMap and populate it
        SealableMap<String, Integer> map = new SealableMap<String, Integer>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Obtain the values collection
        Collection<Integer> values = map.values();

        // Verify the collection is a SealableList (the implementation used by values())
        assertTrue("values() should return a SealableList",
                values instanceof SealableList);

        // Verify the collection contains exactly the map's values (order not guaranteed)
        assertEquals("Collection size should match map size", 3, values.size());
        assertTrue("Collection should contain 1", values.contains(1));
        assertTrue("Collection should contain 2", values.contains(2));
        assertTrue("Collection should contain 3", values.contains(3));

        // Modifying the returned collection must NOT affect the original map
        // (the collection is a copy of the map's values at the time of call)
        ((SealableList<Integer>) values).add(99);
        assertEquals("Modified collection should have size 4", 4, values.size());
        assertEquals("Map size must remain unchanged", 3, map.size());
        assertFalse("Map must not contain the newly added value", map.containsValue(99));

        // Adding a new entry to the map after values() was called must NOT appear in the old collection
        map.put("four", 4);
        assertEquals("Map size after adding new entry should be 4", 4, map.size());
        assertFalse("Previously obtained collection must not contain the new value",
                values.contains(4));

        // The new values() call should reflect the updated map
        Collection<Integer> newValues = map.values();
        assertEquals("New collection should reflect all four values", 4, newValues.size());
        assertTrue("New collection should contain the newly added value", newValues.contains(4));
        // Ensure the new collection is also a SealableList
        assertTrue(newValues instanceof SealableList);
    }
}
