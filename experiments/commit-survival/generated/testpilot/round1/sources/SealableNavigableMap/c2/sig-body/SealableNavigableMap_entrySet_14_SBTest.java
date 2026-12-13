package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.util.*;
import java.util.function.Supplier;
import java.util.Map.Entry;

/**
 * Tests the {@code entrySet()} method of {@link SealableNavigableMap}.
 * The test verifies that the returned set is a live view of the map and that
 * it respects the sealing behaviour supplied via the {@code Supplier<Boolean>}.
 */
public class SealableNavigableMap_entrySet_14_SBTest {

    @Test
    public void testEntrySet() {
        // ----- set‑up a mutable underlying map -----
        NavigableMap<String, Integer> backing = new TreeMap<>();
        backing.put("a", 1);
        backing.put("b", 2);

        // ----- a mutable supplier that we can flip to “sealed” -----
        @SuppressWarnings("unchecked")
        Supplier<Boolean> sealedSupplier = Mockito.mock(Supplier.class);
        // initially not sealed
        Mockito.when(sealedSupplier.get()).thenReturn(false);

        // ----- create the SealableNavigableMap using the supplier -----
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(backing, sealedSupplier);

        // ----- obtain the entry set -----
        Set<Entry<String, Integer>> entrySet = map.entrySet();

        // ----- basic live‑view assertions -----
        assertThat(entrySet, hasSize(2));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("a", 1)));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("b", 2)));

        // verify that modifications through the entry set affect the map
        Iterator<Entry<String, Integer>> it = entrySet.iterator();
        Entry<String, Integer> first = it.next();
        boolean removed = entrySet.remove(first);
        assertTrue("Removal through entrySet should succeed while not sealed", removed);
        assertThat(map, aMapWithSize(1));
        assertFalse(map.containsKey(first.getKey()));

        // ----- now seal the map -----
        Mockito.when(sealedSupplier.get()).thenReturn(true);

        // any mutating operation on the entry set must now fail
        Entry<String, Integer> dummy = new AbstractMap.SimpleEntry<>("c", 3);
        try {
            entrySet.add(dummy);
            fail("add() should have thrown IllegalStateException when sealed");
        } catch (IllegalStateException | UnsupportedOperationException e) {
            // expected – the exact exception type depends on SealableSet implementation
        }

        try {
            entrySet.remove(dummy);
            fail("remove() should have thrown IllegalStateException when sealed");
        } catch (IllegalStateException | UnsupportedOperationException e) {
            // expected
        }

        // the underlying map must remain unchanged after the failed attempts
        assertThat(map, aMapWithSize(1));
        assertFalse(map.containsKey("c"));
    }
}
