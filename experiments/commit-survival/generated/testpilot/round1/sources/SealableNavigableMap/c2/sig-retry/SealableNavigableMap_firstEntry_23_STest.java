package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.TreeMap;

/**
 * Tests for {@link SealableNavigableMap#firstEntry()}.
 */
public class SealableNavigableMap_firstEntry_23_STest {

    @Test
    public void testFirstEntry() {
        // Create an empty SealableNavigableMap and verify firstEntry returns null.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(new TreeMap<Integer, String>());
        assertNull("firstEntry() should return null for an empty map", map.firstEntry());

        // Populate the map with out‑of‑order keys.
        map.put(5, "five");
        map.put(1, "one");
        map.put(3, "three");

        // The smallest key is 1, so firstEntry should reflect that.
        Map.Entry<Integer, String> first = map.firstEntry();
        assertNotNull("firstEntry() should not be null after entries are added", first);
        assertEquals("The key of the first entry should be the smallest key (1)", Integer.valueOf(1), first.getKey());
        assertEquals("The value of the first entry should match the inserted value", "one", first.getValue());

        // Changing the value via the entry should update the map (when not sealed).
        first.setValue("ONE");
        assertEquals("The map should reflect the updated value after setValue()", "ONE", map.get(1));

        // Seal the map – further modifications should be prohibited.
        map.seal();

        // firstEntry should still return the same entry after sealing.
        Map.Entry<Integer, String> sealedFirst = map.firstEntry();
        assertNotNull("firstEntry() should still be non‑null after sealing", sealedFirst);
        assertEquals("Key should remain unchanged after sealing", Integer.valueOf(1), sealedFirst.getKey());
        assertEquals("Value should remain unchanged after sealing", "ONE", sealedFirst.getValue());

        // Attempting to modify the entry after sealing must throw UnsupportedOperationException.
        try {
            sealedFirst.setValue("changed");
            fail("setValue() on an entry from a sealed map should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // Expected path – test passes.
        }
    }
}
