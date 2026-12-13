package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class SealableNavigableMap_pollFirstEntry_34_STest {

    @Test
    public void testPollFirstEntry() {
        // Create a mutable SealableNavigableMap and populate it
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>();
        map.put(2, "b");
        map.put(1, "a");
        map.put(3, "c");

        // pollFirstEntry should return the entry with the smallest key (1)
        Map.Entry<Integer, String> first = map.pollFirstEntry();
        assertNotNull("First entry should not be null", first);
        assertEquals("Key of first entry should be 1", Integer.valueOf(1), first.getKey());
        assertEquals("Value of first entry should be 'a'", "a", first.getValue());

        // The map should now contain the remaining two entries
        assertEquals("Map size should be 2 after polling first entry", 2, map.size());
        assertEquals("New first key should be 2", Integer.valueOf(2), map.firstKey());

        // Seal the map – further structural modifications must be prohibited
        map.seal();

        // After sealing, pollFirstEntry must throw UnsupportedOperationException
        try {
            map.pollFirstEntry();
            fail("Expected UnsupportedOperationException after sealing the map");
        } catch (UnsupportedOperationException expected) {
            // Expected exception – test passes
        }
    }
}
