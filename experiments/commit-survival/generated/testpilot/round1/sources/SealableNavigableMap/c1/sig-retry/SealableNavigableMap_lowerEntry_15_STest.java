package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.TreeMap;

/**
 * Tests for {@link SealableNavigableMap#lowerEntry(Object)}.
 */
public class SealableNavigableMap_lowerEntry_15_STest {

    @Test
    public void testLowerEntry() {
        // Arrange: create a mutable SealableNavigableMap and populate it.
        // The concrete constructor requires an underlying NavigableMap (a TreeMap in this case).
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(new TreeMap<>());

        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Act & Assert: lowerEntry should return the greatest key strictly less than the supplied key.
        Map.Entry<Integer, String> e1 = map.lowerEntry(3);
        assertNotNull("lowerEntry(3) should not be null", e1);
        assertThat(e1.getKey(), Matchers.is(1));
        assertThat(e1.getValue(), Matchers.is("one"));

        Map.Entry<Integer, String> e2 = map.lowerEntry(4);
        assertNotNull("lowerEntry(4) should not be null", e2);
        assertThat(e2.getKey(), Matchers.is(3));
        assertThat(e2.getValue(), Matchers.is("three"));

        // When there is no lower key, null must be returned.
        assertNull("lowerEntry(1) should be null because no key is less than 1", map.lowerEntry(1));

        // The map can still be used after any read‑only operation; we omit sealing here
        // because the current SealableNavigableMap implementation does not expose a public seal() method.
        Map.Entry<Integer, String> e3 = map.lowerEntry(5);
        assertNotNull("lowerEntry(5) should still work", e3);
        assertThat(e3.getKey(), Matchers.is(3));
        assertThat(e3.getValue(), Matchers.is("three"));
    }
}
