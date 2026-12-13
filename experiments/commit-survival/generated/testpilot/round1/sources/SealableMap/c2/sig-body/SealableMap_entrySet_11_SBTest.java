package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.AbstractMap;

public class SealableMap_entrySet_11_SBTest {

    @Test
    public void testEntrySet() {
        // create a mutable SealableMap and populate it
        Map<String, Integer> backing = new HashMap<>();
        SealableMap<String, Integer> sealable = new SealableMap<>(backing);
        sealable.put("a", 1);
        sealable.put("b", 2);

        // obtain the entry set and verify its contents
        Set<Map.Entry<String, Integer>> entrySet = sealable.entrySet();
        assertEquals(2, entrySet.size());
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("a", 1)));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("b", 2)));

        // modify the map via the entry set (remove an entry)
        boolean removed = entrySet.remove(new AbstractMap.SimpleEntry<>("a", 1));
        assertTrue("Entry should be removable before sealing", removed);
        assertEquals(1, sealable.size());
        assertFalse(sealable.containsKey("a"));

        // add a new entry via the entry set
        boolean added = entrySet.add(new AbstractMap.SimpleEntry<>("c", 3));
        assertTrue("Entry should be addable before sealing", added);
        assertEquals(2, sealable.size());
        assertEquals(Integer.valueOf(3), sealable.get("c"));

        // now seal the map
        sealable.seal();

        // after sealing, attempts to modify the entry set must fail
        Set<Map.Entry<String, Integer>> sealedEntrySet = sealable.entrySet();

        // removal should throw an exception
        try {
            sealedEntrySet.remove(new AbstractMap.SimpleEntry<>("b", 2));
            fail("Expected an exception when removing from a sealed entry set");
        } catch (RuntimeException e) {
            // Expected – the exact type may be IllegalStateException or UnsupportedOperationException
        }

        // addition should also throw an exception
        try {
            sealedEntrySet.add(new AbstractMap.SimpleEntry<>("d", 4));
            fail("Expected an exception when adding to a sealed entry set");
        } catch (RuntimeException e) {
            // Expected – the exact type may be IllegalStateException or UnsupportedOperationException
        }

        // verify that the map content has not changed after the failed operations
        assertEquals(2, sealable.size());
        assertTrue(sealable.containsKey("b"));
        assertFalse(sealable.containsKey("d"));
    }
}
