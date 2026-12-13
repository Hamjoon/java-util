package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.TreeMap;
import java.lang.reflect.Field;

/**
 * Tests for {@link SealableNavigableMap#pollLastEntry()}.
 */
public class SealableNavigableMap_pollLastEntry_35_SBTest {

    @Test
    public void testPollLastEntry() throws Exception {
        // --------------------------------------------------------------------
        // 1. Verify normal (un‑sealed) behaviour – the last entry is returned
        //    and removed from the map.
        // --------------------------------------------------------------------
        TreeMap<Integer, String> backing = new TreeMap<>();
        backing.put(1, "a");
        backing.put(2, "b");
        backing.put(3, "c");

        // Explicitly specify the generic types for the constructor to avoid
        // type‑inference compilation errors.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>(backing);

        // pollLastEntry should return the entry with key 3
        Map.Entry<Integer, String> last = map.pollLastEntry();
        assertNotNull("pollLastEntry should not return null when map is non‑empty", last);
        assertEquals(Integer.valueOf(3), last.getKey());
        assertEquals("c", last.getValue());

        // the entry must have been removed from the map
        assertEquals(2, map.size());
        assertFalse("Key 3 should no longer be present", map.containsKey(3));

        // --------------------------------------------------------------------
        // 2. Verify that the method respects the sealed state – it must throw
        //    an IllegalStateException after the map has been sealed.
        // --------------------------------------------------------------------
        // Use reflection to set the private 'sealed' flag to true (in case a
        // public seal() method is not available in this version of the library).
        Field sealedField = SealableNavigableMap.class.getDeclaredField("sealed");
        sealedField.setAccessible(true);
        sealedField.set(map, true);

        try {
            map.pollLastEntry();
            fail("Expected IllegalStateException when pollLastEntry is invoked on a sealed map");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes.
        }
    }
}
