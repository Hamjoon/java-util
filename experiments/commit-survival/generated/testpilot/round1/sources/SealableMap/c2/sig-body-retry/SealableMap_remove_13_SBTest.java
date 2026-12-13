package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_remove_13_SBTest {

    @Test
    public void testRemove() {
        // create a SealableMap and populate it
        SealableMap<String, Integer> map = new SealableMap<String, Integer>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // --- normal (un‑sealed) removal ------------------------------------
        // remove an existing key
        Integer removed = map.remove("two");
        assertEquals(Integer.valueOf(2), removed);
        assertFalse("Key \"two\" should have been removed", map.containsKey("two"));
        assertEquals("Map size should be 2 after removal", 2, map.size());

        // remove a non‑existent key – should return null and leave map unchanged
        assertNull("Removing a missing key must return null", map.remove("missing"));
        assertEquals("Map size must stay unchanged after removing missing key", 2, map.size());

        // --- sealed behaviour ---------------------------------------------
        // seal the map – after this any mutating operation must fail
        // Use reflection so the test compiles even if the seal() method is not
        // declared in the public API of SealableMap.
        try {
            java.lang.reflect.Method sealMethod = map.getClass().getMethod("seal");
            sealMethod.invoke(map);
        } catch (Exception e) {
            // If the method does not exist, re‑throw as a runtime exception – the test
            // would be invalid in that case.
            throw new RuntimeException("Unable to seal the map via reflection", e);
        }

        try {
            map.remove("one");
            fail("Expected IllegalStateException when calling remove on a sealed map");
        } catch (IllegalStateException expected) {
            // expected exception – test passes
        }

        // ensure the map content is unchanged after the failed removal attempt
        assertTrue("Key \"one\" must still be present after failed removal", map.containsKey("one"));
        assertEquals("Map size must remain 2 after failed removal", 2, map.size());
    }
}
