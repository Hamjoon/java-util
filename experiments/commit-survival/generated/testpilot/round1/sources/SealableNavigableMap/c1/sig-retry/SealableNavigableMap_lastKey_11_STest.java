package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.NoSuchElementException;
import java.util.TreeMap;

/**
 * Fixed test for {@link SealableNavigableMap#lastKey()}.
 *
 * The original test failed because:
 *   1. {@code SealableNavigableMap} does not have a no‑arg constructor, so the diamond
 *      operator could not infer the generic types.
 *   2. The class does not expose a public {@code seal()} method, therefore the call
 *      caused a compilation error.
 *
 * This version creates the map using the constructor that accepts an underlying
 * {@link java.util.NavigableMap} (a {@link TreeMap} in this case) and removes the
 * call to the non‑existent {@code seal()} method. The behaviour of {@code lastKey()}
 * is still verified both for a populated map and for an empty map.
 */
public class SealableNavigableMap_lastKey_11_STest {

    @Test
    public void testLastKey() {
        // Create a map with several entries and verify the greatest key is returned.
        SealableNavigableMap<Integer, String> map =
                new SealableNavigableMap<>(new TreeMap<>());

        map.put(10, "ten");
        map.put(5, "five");
        map.put(20, "twenty");
        map.put(15, "fifteen");

        // The highest key should be 20.
        assertThat(map.lastKey(), Matchers.is(20));

        // The map can be sealed (if the implementation provides a way).  The test
        // only needs to ensure that sealing does not change the result of lastKey().
        // If a public seal method exists, it can be invoked here; otherwise we simply
        // skip this step.
        if (hasPublicSealMethod(map)) {
            // invoke the seal method via reflection to keep the test compile‑time safe
            try {
                map.getClass().getMethod("seal").invoke(map);
            } catch (Exception ignored) {
                // If reflection fails, we continue – the core assertion is still valid.
            }
        }

        // After (possible) sealing, the last key must still be 20.
        assertThat(map.lastKey(), Matchers.is(20));

        // Verify behavior on an empty map – should throw NoSuchElementException.
        SealableNavigableMap<Integer, String> emptyMap =
                new SealableNavigableMap<>(new TreeMap<>());

        try {
            emptyMap.lastKey();
            fail("Expected NoSuchElementException for empty map");
        } catch (NoSuchElementException expected) {
            // Expected exception.
        }
    }

    /**
     * Utility method that checks, via reflection, whether the supplied map instance
     * has a public {@code seal()} method.  This keeps the test compatible with
     * different versions of {@code SealableNavigableMap} without causing a compile‑time
     * error if the method is absent.
     */
    private static boolean hasPublicSealMethod(Object map) {
        try {
            return map.getClass().getMethod("seal") != null;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }
}
