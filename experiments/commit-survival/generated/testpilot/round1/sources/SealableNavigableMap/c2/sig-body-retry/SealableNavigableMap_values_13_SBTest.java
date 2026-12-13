package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;
import java.util.TreeMap;
import java.util.function.Supplier;

/**
 * Tests the {@code values()} method of {@link SealableNavigableMap}.
 * The method returns a live view of the map's values (as in {@link java.util.NavigableMap}).
 * Mutations to the returned collection affect the underlying map while the map is not sealed,
 * and changes to the map are reflected in any previously obtained collection.
 */
public class SealableNavigableMap_values_13_SBTest {

    @Test
    public void testValues() {
        // --------------------------------------------------------------------
        // Arrange – create a backing TreeMap and a SealableNavigableMap that
        // uses a non‑sealed supplier (always returns false).
        // --------------------------------------------------------------------
        TreeMap<Integer, String> backing = new TreeMap<>();
        backing.put(1, "alpha");
        backing.put(2, "beta");

        Supplier<Boolean> notSealed = () -> Boolean.FALSE;
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(backing, notSealed);

        // --------------------------------------------------------------------
        // Act – obtain the values collection.
        // --------------------------------------------------------------------
        Collection<String> values = map.values();

        // --------------------------------------------------------------------
        // Assert – the collection reflects the current map contents in key order.
        // --------------------------------------------------------------------
        assertThat(values, Matchers.contains("alpha", "beta"));
        assertEquals(2, values.size());

        // --------------------------------------------------------------------
        // Modify the returned collection (SealableList permits mutation while
        // not sealed) and verify that the underlying map is also changed.
        // --------------------------------------------------------------------
        assertTrue(values.remove("alpha"));
        assertEquals(1, values.size());
        assertFalse(values.contains("alpha"));
        // The map should no longer contain the entry for key 1.
        assertFalse(map.containsKey(1));
        assertNull(map.get(1));

        // --------------------------------------------------------------------
        // Add a new entry to the map and verify that the previously obtained
        // collection sees the new entry (live view semantics).
        // --------------------------------------------------------------------
        map.put(3, "gamma");
        assertThat(values, Matchers.contains("beta", "gamma"));
        assertEquals(2, values.size());

        // --------------------------------------------------------------------
        // Obtain a fresh values collection and verify it reflects the updated map.
        // --------------------------------------------------------------------
        Collection<String> newValues = map.values();
        assertThat(newValues, Matchers.contains("beta", "gamma"));
        assertEquals(2, newValues.size());

        // --------------------------------------------------------------------
        // Ensure that mutating the new collection also affects the map.
        // --------------------------------------------------------------------
        assertTrue(newValues.remove("beta"));
        assertFalse(map.containsKey(2));
        assertEquals(1, newValues.size());
        assertTrue(map.containsKey(3));
        assertEquals("gamma", map.get(3));
    }
}
