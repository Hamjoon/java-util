package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

public class SealableMap_keySet_9_SBTest {

    @Test
    public void testKeySet() {
        // Prepare a mutable backing map
        Map<String, Integer> backing = new HashMap<>();
        backing.put("alpha", 1);
        backing.put("beta", 2);

        // Supplier that reports whether the map is sealed
        AtomicBoolean sealedFlag = new AtomicBoolean(false);
        Supplier<Boolean> sealedSupplier = sealedFlag::get;

        // Create the SealableMap
        SealableMap<String, Integer> sealableMap = new SealableMap<>(backing, sealedSupplier);

        // Obtain the key set
        Set<String> keySet = sealableMap.keySet();

        // ---- Basic Set behaviour before sealing ----
        // It should contain the initial keys
        assertTrue(keySet.containsAll(Arrays.asList("alpha", "beta")));
        assertEquals(2, keySet.size());

        // Removing a key via the set should affect the underlying map
        assertTrue(keySet.remove("alpha"));
        assertFalse(keySet.contains("alpha"));
        assertFalse(sealableMap.containsKey("alpha"));
        assertEquals(1, keySet.size());

        // Adding a new key via the set should add it to the map
        assertTrue(keySet.add("gamma"));
        assertTrue(keySet.contains("gamma"));
        assertTrue(sealableMap.containsKey("gamma"));
        assertEquals(Integer.valueOf(0), sealableMap.get("gamma")); // default int value (null) but map put null; we just check presence
        assertEquals(2, keySet.size());

        // ---- Seal the map and verify mutating operations are blocked ----
        sealedFlag.set(true);

        // contains should still work
        assertTrue(keySet.contains("beta"));
        assertTrue(keySet.contains("gamma"));

        // Attempt to remove after sealing – should throw IllegalStateException
        try {
            keySet.remove("beta");
            fail("Expected IllegalStateException when removing from a sealed keySet");
        } catch (IllegalStateException expected) {
            // expected
        }

        // Attempt to add after sealing – should throw IllegalStateException
        try {
            keySet.add("delta");
            fail("Expected IllegalStateException when adding to a sealed keySet");
        } catch (IllegalStateException expected) {
            // expected
        }

        // The set should still reflect the current keys of the map
        assertEquals(new HashSet<>(Arrays.asList("beta", "gamma")), new HashSet<>(keySet));
    }
}
