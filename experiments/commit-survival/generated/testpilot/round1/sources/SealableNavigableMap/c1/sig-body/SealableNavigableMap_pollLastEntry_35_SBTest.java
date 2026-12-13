package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.TreeMap;

/**
 * Tests for {@link SealableNavigableMap#pollLastEntry()}.
 */
public class SealableNavigableMap_pollLastEntry_35_SBTest {

    @Test
    public void testPollLastEntry() {
        // -----------------------------------------------------------------
        // 1. Verify normal (un‑sealed) behaviour: the highest entry is returned
        //    and removed from the map.
        // -----------------------------------------------------------------
        TreeMap<Integer, String> backing = new TreeMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");

        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(backing);

        // The map is not sealed yet – pollLastEntry should succeed.
        Map.Entry<Integer, String> last = map.pollLastEntry();
        assertNotNull("pollLastEntry should return the highest entry", last);
        assertEquals("The highest key should be 3", Integer.valueOf(3), last.getKey());
        assertEquals("The value for key 3 should be \"three\"", "three", last.getValue());

        // The entry must have been removed from the map.
        assertFalse("Key 3 must have been removed after pollLastEntry", map.containsKey(3));
        assertEquals("Map size should now be 2", 2, map.size());

        // -----------------------------------------------------------------
        // 2. Verify that after sealing the map, pollLastEntry throws.
        // -----------------------------------------------------------------
        map.seal(); // make the map immutable / sealed

        try {
            map.pollLastEntry();
            fail("Expected IllegalStateException when calling pollLastEntry on a sealed map");
        } catch (IllegalStateException e) {
            // Expected path – the exception message is not part of the contract,
            // but we check that an IllegalStateException is indeed thrown.
            assertTrue("Exception message should mention sealing",
                    e.getMessage().toLowerCase().contains("sealed"));
        }
    }
}
