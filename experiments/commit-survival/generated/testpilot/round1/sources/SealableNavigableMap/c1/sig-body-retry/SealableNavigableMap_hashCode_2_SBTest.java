package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeMap;

/**
 * Tests that SealableNavigableMap.hashCode() simply delegates to the
 * underlying NavigableMap's hashCode implementation.
 */
public class SealableNavigableMap_hashCode_2_SBTest {

    @Test
    public void testHashCode() {
        // Create an underlying map and populate it.
        TreeMap<String, Integer> underlying = new TreeMap<>();
        underlying.put("a", 1);
        underlying.put("b", 2);

        // Wrap the underlying map with a SealableNavigableMap.
        // Explicit type arguments are required for the constructor call.
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<String, Integer>(underlying);

        // The hashCode of the wrapper must equal the hashCode of the underlying map.
        assertEquals("Initial hashCode should match underlying map",
                     underlying.hashCode(), map.hashCode());

        // Mutate the map through the wrapper and verify the hashCode stays in sync.
        map.put("c", 3);
        assertEquals("HashCode after addition should match underlying map",
                     underlying.hashCode(), map.hashCode());

        // Remove an entry and verify again.
        map.remove("a");
        assertEquals("HashCode after removal should match underlying map",
                     underlying.hashCode(), map.hashCode());
    }
}
