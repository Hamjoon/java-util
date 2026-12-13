package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeMap;
import java.util.Map;

/**
 * Tests for {@link SealableNavigableMap#firstEntry()}.
 */
public class SealableNavigableMap_firstEntry_23_SBTest {

    @Test
    public void testFirstEntry() {
        // ----- Scenario 1: non‑empty map -----
        // Use a TreeMap (which implements NavigableMap) as the backing map.
        TreeMap<String, Integer> backing = new TreeMap<>();
        backing.put("b", 2);
        backing.put("a", 1); // smallest key
        backing.put("c", 3);

        // Explicitly specify the generic arguments on the constructor call
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<String, Integer>(backing);

        // The firstEntry should correspond to the smallest key ("a").
        Map.Entry<String, Integer> first = map.firstEntry();
        assertNotNull("firstEntry() should not return null for a non‑empty map", first);
        assertEquals("The key of the first entry should be the smallest key", "a", first.getKey());
        assertEquals("The value of the first entry should match the inserted value",
                     Integer.valueOf(1), first.getValue());

        // ----- Scenario 2: empty map -----
        SealableNavigableMap<String, Integer> emptyMap =
                new SealableNavigableMap<String, Integer>(new TreeMap<String, Integer>());
        assertNull("firstEntry() should return null for an empty map", emptyMap.firstEntry());
    }
}
