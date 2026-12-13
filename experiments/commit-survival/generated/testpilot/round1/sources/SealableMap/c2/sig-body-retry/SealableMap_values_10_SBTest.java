package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SealableMap#values()}.
 */
public class SealableMap_values_10_SBTest {

    @Test
    public void testValues() {
        // --------------------------------------------------------------------
        // 1. Build a SealableMap with a few entries and verify the values()
        //    collection reflects the current map contents.
        // --------------------------------------------------------------------
        Map<String, Integer> backing = new HashMap<>();
        backing.put("one", 1);
        backing.put("two", 2);
        backing.put("three", 3);

        // SealableMap does not provide a constructor that accepts a Map, so we
        // create an empty instance and populate it via putAll().
        SealableMap<String, Integer> sealable = new SealableMap<>();
        sealable.putAll(backing);
        Collection<Integer> values = sealable.values();

        // The collection should contain exactly the three values (order is not guaranteed)
        assertThat(values, Matchers.containsInAnyOrder(1, 2, 3));
        assertEquals(3, values.size());

        // --------------------------------------------------------------------
        // 2. The collection returned by values() is a copy – mutating it must NOT
        //    affect the underlying map.
        // --------------------------------------------------------------------
        try {
            values.remove(2);
        } catch (UnsupportedOperationException ignored) {
            // Some implementations may be immutable; the important part is that the map stays unchanged.
        }

        // The original map must still contain all three entries.
        assertEquals(Integer.valueOf(1), sealable.get("one"));
        assertEquals(Integer.valueOf(2), sealable.get("two"));
        assertEquals(Integer.valueOf(3), sealable.get("three"));
        assertEquals(3, sealable.size());

        // --------------------------------------------------------------------
        // 3. After sealing the map, the collection returned by values() must be
        //    unmodifiable (any attempt to modify it should throw an exception).
        // --------------------------------------------------------------------
        sealable.seal(); // make the map sealed

        Collection<Integer> sealedValues = sealable.values();

        // The sealed collection must still contain the same values.
        assertThat(sealedValues, Matchers.containsInAnyOrder(1, 2, 3));

        // Attempt to modify the sealed collection – expect a RuntimeException
        // (the exact type is implementation‑specific, so we catch any RuntimeException).
        try {
            sealedValues.add(99);
            fail("Expected an exception when adding to a sealed values collection");
        } catch (RuntimeException ignored) {
            // Expected path
        }

        try {
            sealedValues.remove(1);
            fail("Expected an exception when removing from a sealed values collection");
        } catch (RuntimeException ignored) {
            // Expected path
        }

        // The map must remain unchanged after the failed mutation attempts.
        assertEquals(Integer.valueOf(1), sealable.get("one"));
        assertEquals(Integer.valueOf(2), sealable.get("two"));
        assertEquals(Integer.valueOf(3), sealable.get("three"));
        assertEquals(3, sealable.size());
    }
}
