package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeMap;

/**
 * Tests for {@link SealableNavigableMap#containsValue(Object)}.
 */
public class SealableNavigableMap_containsValue_6_SBTest {

    @Test
    public void testContainsValue() {
        // Create a SealableNavigableMap and populate it with several entries,
        // including a null value to verify null handling.
        SealableNavigableMap<String, Integer> map =
                new SealableNavigableMap<String, Integer>(new TreeMap<>());

        map.put("one", 1);
        map.put("two", 2);
        map.put("nullValue", null);

        // Positive checks – values that are present.
        assertTrue("Map should contain value 1", map.containsValue(1));
        assertTrue("Map should contain value 2", map.containsValue(2));
        assertTrue("Map should contain a null value", map.containsValue(null));

        // Negative check – a value that is not present.
        assertFalse("Map should not contain value 99", map.containsValue(99));

        // If the implementation provides a seal operation, it can be exercised here.
        // The current version of SealableNavigableMap does not expose a public seal()
        // method, so we simply verify that containsValue works on the mutable map.
    }
}
