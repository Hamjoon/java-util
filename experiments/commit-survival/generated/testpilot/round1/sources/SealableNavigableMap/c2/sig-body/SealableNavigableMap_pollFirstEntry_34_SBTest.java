package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.TreeMap;

public class SealableNavigableMap_pollFirstEntry_34_SBTest {

    @Test
    public void testPollFirstEntry() {
        // Prepare a backing NavigableMap with known ordering
        TreeMap<Integer, String> backing = new TreeMap<>();
        backing.put(2, "b");
        backing.put(1, "a");
        backing.put(3, "c");

        // Wrap it with SealableNavigableMap
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(backing);

        // Verify normal (unsealed) behavior
        Map.Entry<Integer, String> first = sealable.pollFirstEntry();
        assertNotNull("First entry should not be null", first);
        assertEquals("Key of first entry should be 1", Integer.valueOf(1), first.getKey());
        assertEquals("Value of first entry should be 'a'", "a", first.getValue());
        // The entry should have been removed from the map
        assertFalse("Map should no longer contain key 1", sealable.containsKey(1));
        assertEquals("Map size should be reduced by one", 2, sealable.size());

        // Seal the map and ensure pollFirstEntry now throws
        sealable.seal();
        try {
            sealable.pollFirstEntry();
            fail("Expected IllegalStateException when polling a sealed map");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}
