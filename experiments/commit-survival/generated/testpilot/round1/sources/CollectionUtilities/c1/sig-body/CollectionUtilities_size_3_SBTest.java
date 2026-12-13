package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CollectionUtilities_size_3_SBTest {

    @Test
    public void testSize() {
        // Null collection should return 0
        assertEquals("Size of null collection should be 0", 0, CollectionUtilities.size(null));

        // Empty collection should return 0
        List<String> empty = Collections.emptyList();
        assertEquals("Size of empty collection should be 0", 0, CollectionUtilities.size(empty));

        // Non‑empty collection should return its actual size
        List<Integer> numbers = new ArrayList<>();
        numbers.add(10);
        numbers.add(20);
        numbers.add(30);
        assertEquals("Size of collection with three elements should be 3", 3, CollectionUtilities.size(numbers));
    }
}
