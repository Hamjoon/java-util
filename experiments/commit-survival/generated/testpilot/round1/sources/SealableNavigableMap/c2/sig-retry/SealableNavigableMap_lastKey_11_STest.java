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
        // Populate a map with several keys and verify the highest key is returned.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(10, "ten");
        map.put(5, "five");
        map.put(20, "twenty");
        assertThat(map.lastKey(), Matchers.is(20));

        // Verify that calling lastKey on an empty map throws NoSuchElementException.
        SealableNavigableMap<Integer, String> empty = new SealableNavigableMap<Integer, String>();
        try {
            empty.lastKey();
            fail("Expected NoSuchElementException when calling lastKey() on an empty SealableNavigableMap");
        } catch (NoSuchElementException expected) {
            // Expected exception – test passes.
        }
    }
}
