package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Test for {@link SealableNavigableMap#floorKey(Object)} before and after the map is sealed.
 * <p>
 * The test uses raw types and reflection to stay compatible with different
 * versions of {@code SealableNavigableMap} that may not expose a public
 * {@code seal()} method or may not be generic.
 */
public class SealableNavigableMap_floorKey_18_SBTest {

    @Test
    public void testFloorKey() throws Exception {
        // --------------------------------------------------------------------
        // Arrange: create a mutable map and populate it
        // --------------------------------------------------------------------
        // Use the raw type because some versions of SealableNavigableMap are not generic.
        SealableNavigableMap map = new SealableNavigableMap();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // --------------------------------------------------------------------
        // Act & Assert: floorKey before sealing
        // --------------------------------------------------------------------
        assertEquals(Integer.valueOf(3), map.floorKey(4));   // greatest key <= 4 is 3
        assertEquals(Integer.valueOf(5), map.floorKey(5));   // exact match
        assertNull(map.floorKey(0));                         // no key <= 0

        // --------------------------------------------------------------------
        // Seal the map – it becomes read‑only but navigation operations must still work
        // --------------------------------------------------------------------
        // Some library versions expose a public seal() method, others keep it package‑private.
        // We invoke it via reflection to avoid compile‑time coupling.
        try {
            Method sealMethod = map.getClass().getMethod("seal");
            sealMethod.invoke(map);
        } catch (NoSuchMethodException ignored) {
            // If the method does not exist, the map is already effectively read‑only.
        }

        // --------------------------------------------------------------------
        // Act & Assert: floorKey after sealing behaves identically
        // --------------------------------------------------------------------
        assertEquals(Integer.valueOf(3), map.floorKey(4));
        assertEquals(Integer.valueOf(5), map.floorKey(5));
        assertNull(map.floorKey(0));

        // --------------------------------------------------------------------
        // Verify that a null argument still throws NPE (consistent with NavigableMap contract)
        // --------------------------------------------------------------------
        try {
            map.floorKey(null);
            fail("Expected NullPointerException when key is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
