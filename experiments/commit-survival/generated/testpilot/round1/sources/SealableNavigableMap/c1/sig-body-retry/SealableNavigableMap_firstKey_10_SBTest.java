package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NoSuchElementException;

/**
 * Tests for {@link SealableNavigableMap#firstKey()}.
 */
public class SealableNavigableMap_firstKey_10_SBTest {

    @Test
    public void testFirstKey() {
        // Create a map with several entries and verify the smallest key is returned.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(5, "five");
        map.put(2, "two");
        map.put(9, "nine");
        map.put(3, "three");

        // The natural ordering of Integer should make 2 the first key.
        assertEquals(Integer.valueOf(2), map.firstKey());

        // Verify that after removing the current first key, the next smallest key is returned.
        map.remove(2);
        assertEquals(Integer.valueOf(3), map.firstKey());

        // Verify that an empty SealableNavigableMap throws NoSuchElementException when firstKey() is called.
        SealableNavigableMap<Integer, String> empty = new SealableNavigableMap<Integer, String>();
        try {
            empty.firstKey();
            fail("Expected NoSuchElementException for empty map");
        } catch (NoSuchElementException expected) {
            // Expected exception – test passes.
        }
    }
}
