package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_iterator_6_SDUTest {

    @Test
    public void testIterator() {
        // Create a case‑insensitive set and add elements with varying case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE");   // duplicate (case‑insensitive)
        set.add("Banana");  // duplicate (case‑insensitive)
        set.add("Cherry");

        // The set should contain only three distinct values.
        assertEquals("Set should contain three distinct elements", 3, set.size());

        // Iterate over the set and capture the elements.
        List<String> iterated = new ArrayList<>();
        for (String s : set) {
            iterated.add(s);
        }

        // The iterator must preserve the original case of the first inserted
        // element for each case‑insensitive key and retain insertion order.
        List<String> expected = Arrays.asList("Apple", "banana", "Cherry");
        assertEquals("Iterator should return elements in insertion order with original case",
                     expected, iterated);
    }
}
