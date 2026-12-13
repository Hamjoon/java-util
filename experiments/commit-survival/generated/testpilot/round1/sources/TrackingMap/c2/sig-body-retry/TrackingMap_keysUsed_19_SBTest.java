package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Set;
import java.util.HashSet;
import java.util.HashMap;

/**
 * Tests for {@link TrackingMap#keysUsed()}.
 */
public class TrackingMap_keysUsed_19_SBTest {

    @Test
    public void testKeysUsed() {
        // Create a TrackingMap and populate it with three entries.
        // TrackingMap does not have a no‑arg constructor, so we wrap a regular HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // No keys have been read yet, so keysUsed() should be empty.
        assertTrue("keysUsed should be empty before any reads", map.keysUsed().isEmpty());

        // Access the key "alpha" via get().
        Integer a = map.get("alpha");
        assertEquals(Integer.valueOf(1), a);

        // After the first read, keysUsed should contain only "alpha".
        Set<String> expectedAfterAlpha = new HashSet<>();
        expectedAfterAlpha.add("alpha");
        assertThat("keysUsed after reading 'alpha'", map.keysUsed(),
                Matchers.containsInAnyOrder(expectedAfterAlpha.toArray()));

        // Access the key "beta" via containsKey().
        boolean hasBeta = map.containsKey("beta");
        assertTrue(hasBeta);

        // keysUsed should now contain both "alpha" and "beta".
        Set<String> expectedAfterBeta = new HashSet<>();
        expectedAfterBeta.add("alpha");
        expectedAfterBeta.add("beta");
        assertThat("keysUsed after reading 'beta'", map.keysUsed(),
                Matchers.containsInAnyOrder(expectedAfterBeta.toArray()));

        // Access a non‑existent key; this should NOT add the key to keysUsed.
        map.get("delta");
        assertThat("keysUsed should not include non‑existent key 'delta'", map.keysUsed(),
                Matchers.containsInAnyOrder(expectedAfterBeta.toArray()));

        // Re‑read an already read key; the set should remain unchanged.
        map.get("alpha");
        assertThat("keysUsed should remain unchanged after re‑reading 'alpha'", map.keysUsed(),
                Matchers.containsInAnyOrder(expectedAfterBeta.toArray()));
    }
}
