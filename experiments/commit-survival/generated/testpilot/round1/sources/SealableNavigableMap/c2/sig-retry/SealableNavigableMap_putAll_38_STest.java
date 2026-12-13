package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SealableNavigableMap#putAll(Map)}.
 */
public class SealableNavigableMap_putAll_38_STest {

    @Test
    public void testPutAll() {
        // Create a SealableNavigableMap and populate it with one entry.
        // The constructor expects a Comparator; passing null uses natural ordering.
        SealableNavigableMap<String, Integer> target = new SealableNavigableMap<>(null);
        target.put("a", 1);

        // Prepare a source map with several entries, including a key that already exists in the target.
        Map<String, Integer> source = new HashMap<>();
        source.put("b", 2);
        source.put("c", 3);
        source.put("a", 10); // this should overwrite the existing entry for "a"

        // Perform the putAll operation.
        target.putAll(source);

        // Verify that all entries from the source are now present in the target,
        // and that the existing key "a" has been overwritten.
        assertEquals("Target map should contain 3 entries after putAll", 3, target.size());
        assertEquals("Value for key 'a' should be overwritten by source map", Integer.valueOf(10), target.get("a"));
        assertEquals(Integer.valueOf(2), target.get("b"));
        assertEquals(Integer.valueOf(3), target.get("c"));

        // Ensure the source map has not been altered by the putAll call.
        assertEquals("Source map size should remain unchanged", 3, source.size());
        assertEquals(Integer.valueOf(10), source.get("a")); // source retains its own value
    }
}
