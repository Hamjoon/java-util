package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * Tests for {@link SealableNavigableMap#descendingKeySet()}.
 */
public class SealableNavigableMap_descendingKeySet_27_SBTest {

    @Test
    public void testDescendingKeySet() {
        // -----------------------------------------------------------------
        // Setup a mutable underlying map and a seal flag
        // -----------------------------------------------------------------
        TreeMap<Integer, String> backing = new TreeMap<>();
        backing.put(1, "a");
        backing.put(2, "b");
        backing.put(3, "c");

        AtomicBoolean sealed = new AtomicBoolean(false);
        Supplier<Boolean> sealedSupplier = sealed::get;

        // Create the sealable map
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(backing, sealedSupplier);

        // -----------------------------------------------------------------
        // Obtain the descending key set and verify its order
        // -----------------------------------------------------------------
        NavigableSet<Integer> descending = map.descendingKeySet();

        List<Integer> expectedOrder = Arrays.asList(3, 2, 1);
        List<Integer> actualOrder = new ArrayList<>(descending);
        assertEquals("Descending key set should present keys in reverse order", expectedOrder, actualOrder);

        // -----------------------------------------------------------------
        // When not sealed, mutating operations should affect the underlying map
        // -----------------------------------------------------------------
        assertTrue("Key 1 should be removable when map is not sealed", descending.remove(1));
        assertFalse("Map should no longer contain key 1 after removal", map.containsKey(1));

        // Re‑insert the removed entry so we can test the sealed behaviour later
        map.put(1, "a");

        // -----------------------------------------------------------------
        // Seal the map and verify that mutating operations are prohibited
        // -----------------------------------------------------------------
        sealed.set(true);
        try {
            descending.remove(2);
            fail("Expected UnsupportedOperationException when removing from a sealed descendingKeySet");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // Also verify that adding a key (which would create a null value entry) is prohibited
        try {
            descending.add(4);
            fail("Expected UnsupportedOperationException when adding to a sealed descendingKeySet");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }
    }
}
