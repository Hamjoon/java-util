package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.NoSuchElementException;

public class SealableNavigableMap_lastKey_11_STest {

    @Test
    public void testLastKey() {
        // Create a map with several entries and verify the greatest key is returned.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>();
        map.put(10, "ten");
        map.put(5, "five");
        map.put(20, "twenty");
        map.put(15, "fifteen");

        // The highest key should be 20.
        assertThat(map.lastKey(), Matchers.is(20));

        // Verify that sealing the map does not affect lastKey().
        map.seal(); // Assuming SealableNavigableMap has a seal() method.
        assertThat(map.lastKey(), Matchers.is(20));

        // Verify behavior on an empty map – should throw NoSuchElementException.
        SealableNavigableMap<Integer, String> emptyMap = new SealableNavigableMap<>();
        try {
            emptyMap.lastKey();
            fail("Expected NoSuchElementException for empty map");
        } catch (NoSuchElementException expected) {
            // Expected exception.
        }
    }
}
