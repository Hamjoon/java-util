package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_iterator_6_SBDUTest {

    @Test
    public void testIterator() {
        // Create a case‑insensitive set and add values that differ only by case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE");   // duplicate (different case) – should be ignored
        set.add("Banana");  // duplicate (different case) – should be ignored
        set.add("Cherry");

        // The set should contain only three distinct elements.
        assertEquals(3, set.size());

        // Iterate over the set and collect the elements.
        List<String> iterated = new ArrayList<>();
        for (String s : set) {
            iterated.add(s);
        }

        // The iterator must return the elements in insertion order
        // and preserve the original case of the first insertion.
        List<String> expected = Arrays.asList("Apple", "banana", "Cherry");
        assertEquals(expected, iterated);
    }
}
