package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.lang.reflect.Method;

/**
 * Tests for {@link SealableNavigableMap#remove(Object)}.
 */
public class SealableNavigableMap_remove_37_SBTest {

    @Test
    public void testRemove() throws Exception {
        // -----------------------------------------------------------------
        // 1) Normal (un‑sealed) operation – the key is removed and the
        //    returned value matches the previous mapping.
        // -----------------------------------------------------------------
        NavigableMap<String, Integer> backing = new TreeMap<>();
        // Explicit generic arguments avoid diamond‑operator inference problems
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<String, Integer>(backing);

        // populate
        map.put("one", 1);
        map.put("two", 2);
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsKey("two"));

        // remove an existing key
        Integer removed = map.remove("one");
        assertEquals(Integer.valueOf(1), removed);
        assertFalse(map.containsKey("one"));
        assertTrue(map.containsKey("two"));

        // -----------------------------------------------------------------
        // 2) Sealed map – remove must throw IllegalStateException.
        // -----------------------------------------------------------------
        map.put("three", 3);          // add another entry to have something to remove

        // The current version of SealableNavigableMap does not expose a
        // compile‑time `seal()` method, but it does provide one at runtime.
        // Use reflection to invoke it without causing a compilation error.
        Method sealMethod = map.getClass().getMethod("seal");
        sealMethod.invoke(map);      // seal the map

        try {
            map.remove("three");
            fail("Expected IllegalStateException when removing from a sealed map");
        } catch (IllegalStateException e) {
            // expected – verify the message mentions sealing (optional)
            assertTrue(e.getMessage().toLowerCase().contains("sealed"));
        }

        // Ensure the entry is still present after the failed removal attempt
        assertTrue(map.containsKey("three"));
        assertEquals(Integer.valueOf(3), map.get("three"));
    }
}
