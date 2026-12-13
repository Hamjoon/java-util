package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeMap;
import java.util.NoSuchElementException;

public class SealableNavigableMap_lastKey_11_SBTest {

    @Test
    public void testLastKey() {
        // Create a SealableNavigableMap backed by a TreeMap and populate it
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(new TreeMap<Integer, String>());
        map.put(10, "ten");
        map.put(5, "five");
        map.put(20, "twenty");

        // Verify that lastKey returns the greatest key present
        assertEquals(Integer.valueOf(20), map.lastKey());

        // Verify that calling lastKey on an empty map throws NoSuchElementException
        SealableNavigableMap<Integer, String> empty = new SealableNavigableMap<>(new TreeMap<Integer, String>());
        try {
            empty.lastKey();
            fail("Expected NoSuchElementException when calling lastKey on an empty SealableNavigableMap");
        } catch (NoSuchElementException expected) {
            // Expected exception – test passes
        }
    }
}
