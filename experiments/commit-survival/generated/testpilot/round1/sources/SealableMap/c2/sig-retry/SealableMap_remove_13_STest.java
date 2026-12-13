package com.cedarsoftware.util;

import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SealableMap_remove_13_STest {

    @Test
    public void testRemove() throws Exception {
        // Create a SealableMap and populate it
        SealableMap<String, Integer> map = new SealableMap<String, Integer>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Remove an existing key and verify the returned value
        Integer removed = map.remove("two");
        assertEquals(Integer.valueOf(2), removed);
        // The key should no longer be present
        assertFalse(map.containsKey("two"));
        // Size should have decreased
        assertEquals(2, map.size());

        // Attempt to remove a non‑existent key; should return null and not affect the map
        Integer notPresent = map.remove("four");
        assertNull(notPresent);
        assertEquals(2, map.size());

        // -----------------------------------------------------------------
        // Seal the map.  The concrete SealableMap implementation used in the
        // test environment may or may not expose a public `seal()` method.
        // To keep the test portable we invoke it via reflection.
        // -----------------------------------------------------------------
        Method sealMethod;
        try {
            sealMethod = map.getClass().getMethod("seal");
            sealMethod.invoke(map);
        } catch (NoSuchMethodException e) {
            // If the method does not exist we cannot perform the sealing part
            // of the test – abort with a clear message.
            fail("SealableMap does not have a public seal() method in this version.");
            return; // unreachable, but keeps the compiler happy
        } catch (InvocationTargetException | IllegalAccessException e) {
            // Propagate any unexpected reflection problems
            throw new RuntimeException("Failed to invoke seal() on SealableMap", e);
        }

        // After sealing, further removals must be prohibited
        try {
            map.remove("one");
            fail("Expected UnsupportedOperationException after sealing the map");
        } catch (UnsupportedOperationException expected) {
            // expected exception – test passes
        }

        // Ensure the map remains unchanged after the failed removal attempt
        assertTrue(map.containsKey("one"));
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(2, map.size());
    }
}
