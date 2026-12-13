package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.TreeMap;

/**
 * Tests for {@link SealableNavigableMap#ceilingEntry(Object)}.
 */
public class SealableNavigableMap_ceilingEntry_19_SBTest {

    @Test
    public void testCeilingEntry() {
        // Arrange: create a mutable SealableNavigableMap backed by a TreeMap and populate it.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>(new TreeMap<Integer, String>());
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Act & Assert: normal (non‑sealed) behavior.
        Map.Entry<Integer, String> e1 = map.ceilingEntry(2);
        assertNotNull("Ceiling entry for 2 should exist", e1);
        assertThat(e1.getKey(), Matchers.is(3));
        assertThat(e1.getValue(), Matchers.is("three"));

        Map.Entry<Integer, String> e2 = map.ceilingEntry(5);
        assertNotNull("Ceiling entry for 5 should be the entry itself", e2);
        assertThat(e2.getKey(), Matchers.is(5));
        assertThat(e2.getValue(), Matchers.is("five"));

        Map.Entry<Integer, String> e3 = map.ceilingEntry(6);
        assertNull("Ceiling entry for 6 should be null (no higher key)", e3);
    }
}
