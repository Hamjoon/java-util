package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Comparator;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link SealableNavigableMap#entrySet()}.
 */
public class SealableNavigableMap_entrySet_14_STest {

    @Test
    public void testEntrySet() {
        // Create a mutable SealableNavigableMap and populate it.
        // The constructor that accepts a Comparator is used because the
        // default (no‑arg) constructor is not public in the library version
        // used for the tests.
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<String, Integer>((Comparator<String>) null);
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Obtain the entry‑set view.
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // The entry set must reflect the map's current size and contents.
        assertEquals("Entry set size should match map size", 3, entrySet.size());
        assertTrue("Entry set should contain key 'alpha'",
                entrySet.stream().anyMatch(e -> e.getKey().equals("alpha") && e.getValue().equals(1)));
        assertTrue("Entry set should contain key 'beta'",
                entrySet.stream().anyMatch(e -> e.getKey().equals("beta") && e.getValue().equals(2)));
        assertTrue("Entry set should contain key 'gamma'",
                entrySet.stream().anyMatch(e -> e.getKey().equals("gamma") && e.getValue().equals(3)));

        // Modify a value through the entry returned by the entry set.
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        Map.Entry<String, Integer> firstEntry = it.next();
        firstEntry.setValue(42);
        assertEquals("Map should reflect the updated value via entrySet",
                Integer.valueOf(42), map.get(firstEntry.getKey()));

        // Seal the map – after sealing, mutating operations on the entry set must be prohibited.
        map.seal();

        // Attempt to remove an entry via the entry set – should throw UnsupportedOperationException.
        try {
            entrySet.remove(firstEntry);
            fail("Expected UnsupportedOperationException when removing from a sealed map's entrySet");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Attempt to modify a value via the entry set after sealing – should also throw UnsupportedOperationException.
        try {
            firstEntry.setValue(99);
            fail("Expected UnsupportedOperationException when setting a value on a sealed map's entry");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // The map must remain unchanged after the failed mutation attempts.
        assertEquals("Map value should remain as previously set (42) after failed mutation",
                Integer.valueOf(42), map.get(firstEntry.getKey()));
        assertEquals("Map size must stay constant after sealing", 3, map.size());
    }
}
