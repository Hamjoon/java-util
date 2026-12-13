package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.*;

public class SealableMap_containsKey_6_SBTest {

    @Test
    public void testContainsKey() {
        // Create a mutable SealableMap and populate it.
        // The constructor that accepts an existing map is used because the
        // no‑arg constructor does not have generic type inference in this
        // version of the library.
        SealableMap<String, Integer> map = new SealableMap<>(new HashMap<>());

        map.put("alpha", 1);
        map.put("beta", 2);

        // Keys that were added must be reported as present.
        assertTrue("Map should contain key \"alpha\"", map.containsKey("alpha"));
        assertTrue("Map should contain key \"beta\"", map.containsKey("beta"));

        // A key that was never added must be reported as absent.
        assertFalse("Map should not contain key \"gamma\"", map.containsKey("gamma"));

        // Null keys are allowed by the underlying map implementation; verify behavior.
        map.put(null, 0);
        assertTrue("Map should contain a null key after insertion", map.containsKey(null));

        // The seal operation (if present) does not affect read‑only methods.
        // In this version of SealableMap the seal() method is not available,
        // so we simply verify that the containment semantics remain unchanged.
        assertTrue("Map should still contain key \"alpha\"", map.containsKey("alpha"));
        assertFalse("Map should still not contain key \"delta\"", map.containsKey("delta"));
    }
}
