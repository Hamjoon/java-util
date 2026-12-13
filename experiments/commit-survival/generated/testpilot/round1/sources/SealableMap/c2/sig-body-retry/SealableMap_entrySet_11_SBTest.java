package com.cedarsoftware.util;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.AbstractMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SealableMap_entrySet_11_SBTest {

    @Test
    public void testEntrySet() throws Exception {
        // create a mutable SealableMap and populate it
        Map<String, Integer> backing = new HashMap<>();
        SealableMap<String, Integer> sealable = new SealableMap<String, Integer>(backing);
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

        // -----------------------------------------------------------------
        // Seal the map.  The concrete SealableMap implementation used in the
        // test environment may expose a `seal()` method, or it may expose a
        // private `sealed` flag.  We handle both possibilities via reflection
        // so the test compiles against any version of the library.
        // -----------------------------------------------------------------
        try {
            // Preferred: a public seal() method
            Method sealMethod = sealable.getClass().getMethod("seal");
            sealMethod.invoke(sealable);
        } catch (NoSuchMethodException nsme) {
            // Fallback: directly set a private boolean field named "sealed"
            try {
                Field sealedField = sealable.getClass().getDeclaredField("sealed");
                sealedField.setAccessible(true);
                sealedField.setBoolean(sealable, true);
            } catch (Exception e) {
                fail("Unable to seal the SealableMap instance: " + e);
            }
        }

        // after sealing, attempts to modify the entry set must fail
        Set<Map.Entry<String, Integer>> sealedEntrySet = sealable.entrySet();

        // removal should throw an exception
        try {
            sealedEntrySet.remove(new AbstractMap.SimpleEntry<>("b", 2));
            fail("Expected an exception when removing from a sealed entry set");
        } catch (RuntimeException e) {
            // Expected – the exact type may be IllegalStateException or
            // UnsupportedOperationException
        }

        // addition should also throw an exception
        try {
            sealedEntrySet.add(new AbstractMap.SimpleEntry<>("d", 4));
            fail("Expected an exception when adding to a sealed entry set");
        } catch (RuntimeException e) {
            // Expected – the exact type may be IllegalStateException or
            // UnsupportedOperationException
        }

        // verify that the map content has not changed after the failed operations
        assertEquals(2, sealable.size());
        assertTrue(sealable.containsKey("b"));
        assertFalse(sealable.containsKey("d"));
    }
}
