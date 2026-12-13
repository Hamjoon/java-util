package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests the {@code contains(Object)} method of {@link CompactSet}.
 * The test manipulates the internal {@code val} field via reflection
 * to exercise all three logical branches:
 * <ul>
 *   <li>when {@code val} is an {@code Object[]} (compact representation)</li>
 *   <li>when {@code val} is a {@code Set} (expanded representation)</li>
 *   <li>when {@code val} is {@code null} (empty set)</li>
 * </ul>
 */
public class CompactSet_contains_3_SBTest {

    @Test
    public void testContains() throws Exception {
        // -----------------------------------------------------------------
        // 1. Compact representation – internal val is an Object[]
        // -----------------------------------------------------------------
        CompactSet<String> compactSet = new CompactSet<>();
        Field valField = CompactSet.class.getDeclaredField("val");
        valField.setAccessible(true);
        // simulate a set that currently holds "alpha" and "beta"
        Object[] arrayBacking = new Object[] { "alpha", "beta" };
        valField.set(compactSet, arrayBacking);

        assertTrue("CompactSet should contain 'alpha' when backed by an array", compactSet.contains("alpha"));
        assertTrue("CompactSet should contain 'beta' when backed by an array", compactSet.contains("beta"));
        assertFalse("CompactSet should not contain 'gamma' when backed by an array", compactSet.contains("gamma"));

        // -----------------------------------------------------------------
        // 2. Expanded representation – internal val is a Set
        // -----------------------------------------------------------------
        Set<String> hashSetBacking = new HashSet<>();
        hashSetBacking.add("delta");
        hashSetBacking.add("epsilon");
        valField.set(compactSet, hashSetBacking);

        assertTrue("CompactSet should contain 'delta' when backed by a Set", compactSet.contains("delta"));
        assertTrue("CompactSet should contain 'epsilon' when backed by a Set", compactSet.contains("epsilon"));
        assertFalse("CompactSet should not contain 'zeta' when backed by a Set", compactSet.contains("zeta"));

        // -----------------------------------------------------------------
        // 3. Empty representation – internal val is null (or any non‑array, non‑Set)
        // -----------------------------------------------------------------
        valField.set(compactSet, null);
        assertFalse("CompactSet should report false for any item when empty", compactSet.contains("anything"));
    }
}
