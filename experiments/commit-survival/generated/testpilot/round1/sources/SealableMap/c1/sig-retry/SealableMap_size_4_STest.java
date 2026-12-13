package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_size_4_STest {

    @Test
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void testSize() {
        // Create an empty SealableMap (raw type because the class is not generic in this version)
        SealableMap map = new SealableMap();
        assertEquals("Initial size should be 0", 0, map.size());

        // Add a few entries and verify the size updates accordingly
        map.put("one", 1);
        assertEquals("Size should be 1 after one insertion", 1, map.size());

        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Size should be 3 after three insertions", 3, map.size());

        // The current version of SealableMap does not expose a public seal() method,
        // so we only verify that the size remains stable after normal operations.
        // Attempt to add a duplicate key and ensure size does not change.
        map.put("one", 10); // replaces existing value
        assertEquals("Size should remain 3 after updating an existing key", 3, map.size());

        // Remove an entry and verify size decreases
        map.remove("two");
        assertEquals("Size should be 2 after removing one entry", 2, map.size());
    }
}
