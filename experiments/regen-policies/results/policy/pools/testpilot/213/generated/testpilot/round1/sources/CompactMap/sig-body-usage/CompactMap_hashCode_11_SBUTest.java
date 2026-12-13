package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code hashCode()} implementation of {@link CompactMap}.
 *
 * The test covers the four logical branches inside the method:
 * <ul>
 *   <li>empty map – should return {@code 0}</li>
 *   <li>single entry – should return {@code keyHash ^ valueHash}</li>
 *   <li>multiple entries stored in an {@code Object[]} – should return the sum of the XORs of each pair</li>
 *   <li>map that has switched to a backing {@code java.util.Map} – the hash code should be delegated to that map</li>
 * </ul>
 *
 * The test does not rely on internal fields; it builds the map through the public API
 * and computes the expected hash code using the same algorithm that {@code CompactMap}
 * uses internally (i.e. {@link java.util.Objects#hashCode(Object)} for keys and values).
 */
public class CompactMap_hashCode_11_SBUTest {

    @Test
    public void testHashCode() {
        // -----------------------------------------------------------------
        // 1. Empty map – should be 0
        // -----------------------------------------------------------------
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertEquals("Empty CompactMap should have hashCode 0", 0, empty.hashCode());

        // -----------------------------------------------------------------
        // 2. Single entry – keyHash ^ valueHash
        // -----------------------------------------------------------------
        CompactMap<String, Integer> single = new CompactMap<>();
        single.put("key", 42);
        int expectedSingle = (("key".hashCode()) ^ (Integer.valueOf(42).hashCode()));
        assertEquals("Single‑entry CompactMap hashCode mismatch", expectedSingle, single.hashCode());

        // -----------------------------------------------------------------
        // 3. Multiple entries stored in an Object[] (the default compact form)
        // -----------------------------------------------------------------
        CompactMap<String, Integer> multi = new CompactMap<>();
        multi.put("a", 1);
        multi.put("b", 2);
        multi.put("c", 3);
        // Expected hash = Σ (keyHash ^ valueHash) for each entry
        int expectedMulti = 0;
        expectedMulti += ("a".hashCode()) ^ (Integer.valueOf(1).hashCode());
        expectedMulti += ("b".hashCode()) ^ (Integer.valueOf(2).hashCode());
        expectedMulti += ("c".hashCode()) ^ (Integer.valueOf(3).hashCode());
        assertEquals("Multi‑entry CompactMap (compact form) hashCode mismatch", expectedMulti, multi.hashCode());

        // -----------------------------------------------------------------
        // 4. Map that has switched to a backing java.util.Map.
        //    CompactMap changes its internal representation after a certain
        //    number of entries (implementation‑specific). Adding enough entries
        //    forces that transition; we then compare against the backing map's
        //    hashCode.
        // -----------------------------------------------------------------
        CompactMap<Integer, String> large = new CompactMap<>();
        // Insert enough distinct entries to trigger the internal Map switch.
        // The exact threshold is not part of the public contract, but 20 entries
        // are safely beyond any reasonable limit.
        for (int i = 0; i < 20; i++) {
            large.put(i, "val" + i);
        }

        // Compute the expected hash code using the standard Map contract:
        // sum of (keyHash ^ valueHash) for each entry, order‑independent.
        int expectedLarge = 0;
        for (int i = 0; i < 20; i++) {
            expectedLarge += Integer.valueOf(i).hashCode() ^ ("val" + i).hashCode();
        }

        // The CompactMap should now delegate to its backing Map, which yields the
        // same result as the manual calculation above.
        assertEquals("Large CompactMap (backed by java.util.Map) hashCode mismatch",
                expectedLarge, large.hashCode());
    }
}
