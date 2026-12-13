package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link SealableMap#remove(Object)}.
 * <p>
 * The original test failed to compile because the {@code SealableMap}
 * class in the current version of the library is not generic and does not
 * expose a {@code seal()} method directly.  The map is therefore used as a
 * raw type and the sealing operation is performed via the {@link Sealable}
 * interface (or, as a safety‑net, via reflection).
 */
public class SealableMap_remove_13_STest {

    @Test
    public void testRemove() {
        // Create a SealableMap and populate it
        SealableMap map = new SealableMap();               // raw type – the class is not generic in this version
        map.put("a", 1);
        map.put("b", 2);
        assertEquals("Initial size should be 2", 2, map.size());

        // Remove an existing key before the map is sealed
        Object removed = map.remove("a");
        assertEquals("Removed value should be the one associated with key 'a'",
                     Integer.valueOf(1), removed);
        assertNull("Key 'a' should no longer be present", map.get("a"));
        assertEquals("Size should decrease after removal", 1, map.size());

        // Seal the map to make it immutable
        // The concrete class does not declare seal() directly, but it implements
        // the Sealable interface.  We invoke the method via that interface,
        // falling back to reflection if the interface is not present.
        if (map instanceof Sealable) {
            ((Sealable) map).seal();
        } else {
            try {
                java.lang.reflect.Method sealMethod = map.getClass().getMethod("seal");
                sealMethod.invoke(map);
            } catch (Exception e) {
                fail("Unable to seal the map: " + e);
            }
        }

        // Attempt to remove another key after sealing – should throw IllegalStateException
        try {
            map.remove("b");
            fail("Expected IllegalStateException when removing from a sealed map");
        } catch (IllegalStateException expected) {
            // expected exception
        }

        // Verify that the map state is unchanged after the failed removal
        assertEquals("Key 'b' should still be present after failed removal",
                     Integer.valueOf(2), map.get("b"));
        assertEquals("Size should remain unchanged after failed removal", 1, map.size());
    }
}
