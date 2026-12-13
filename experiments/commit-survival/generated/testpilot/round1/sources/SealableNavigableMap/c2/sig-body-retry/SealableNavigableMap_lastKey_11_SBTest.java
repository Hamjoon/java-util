package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.NoSuchElementException;

public class SealableNavigableMap_lastKey_11_SBTest {

    @Test
    public void testLastKey() {
        // Populate a map with several entries and verify the highest key is returned.
        NavigableMap<Integer, String> backing = new TreeMap<>();
        backing.put(10, "ten");
        backing.put(5,  "five");
        backing.put(20, "twenty");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>(backing);

        Integer last = map.lastKey();
        assertEquals(Integer.valueOf(20), last);

        // Verify that calling lastKey() on an empty SealableNavigableMap throws NoSuchElementException.
        SealableNavigableMap<Integer, String> empty = new SealableNavigableMap<Integer, String>(new TreeMap<Integer, String>());
        try {
            empty.lastKey();
            fail("Expected NoSuchElementException when calling lastKey() on an empty map");
        } catch (NoSuchElementException expected) {
            // Expected exception – test passes.
        }
    }
}
