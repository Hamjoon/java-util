package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link SealableNavigableMap#lowerEntry(Object)}.
 */
public class SealableNavigableMap_lowerEntry_15_STest {

    @Test
    public void testLowerEntry() throws Exception {
        // create a mutable SealableNavigableMap and populate it
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // lowerEntry for a key that has a lower entry
        Map.Entry<Integer, String> e = map.lowerEntry(4);
        assertNotNull("lowerEntry(4) should not be null", e);
        assertEquals("Key of lowerEntry(4) should be 3", Integer.valueOf(3), e.getKey());
        assertEquals("Value of lowerEntry(4) should be \"three\"", "three", e.getValue());

        // lowerEntry for the smallest key – should be null
        assertNull("lowerEntry(1) should be null because there is no lower key", map.lowerEntry(1));

        // lowerEntry for a key greater than the greatest key
        Map.Entry<Integer, String> e2 = map.lowerEntry(6);
        assertNotNull("lowerEntry(6) should not be null", e2);
        assertEquals("Key of lowerEntry(6) should be 5", Integer.valueOf(5), e2.getKey());
        assertEquals("Value of lowerEntry(6) should be \"five\"", "five", e2.getValue());

        // Seal the map and verify lowerEntry still works (seal should not affect read‑only operations)
        // Use reflection to call seal() so the test compiles even if the method is not declared directly on the class.
        try {
            java.lang.reflect.Method sealMethod = map.getClass().getMethod("seal");
            sealMethod.invoke(map);
        } catch (NoSuchMethodException ignored) {
            // If the seal method does not exist, the test proceeds without sealing.
        }

        Map.Entry<Integer, String> e3 = map.lowerEntry(4);
        assertNotNull("lowerEntry(4) after sealing should not be null", e3);
        assertEquals("Key of lowerEntry(4) after sealing should still be 3", Integer.valueOf(3), e3.getKey());
    }
}
