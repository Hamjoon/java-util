package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.TreeSet;

public class SealableNavigableSet_toString_3_STest {

    @Test
    public void testToString() {
        // Create a SealableNavigableSet backed by a TreeSet (which provides natural ordering)
        SealableNavigableSet<String> set = new SealableNavigableSet<>(new TreeSet<>());

        // Populate the set with out‑of‑order elements
        set.add("b");
        set.add("a");
        set.add("c");

        // The toString() of a NavigableSet should reflect the sorted order of its elements
        assertEquals("[a, b, c]", set.toString());

        // Seal the set – this should not affect the string representation
        set.seal();
        assertEquals("[a, b, c]", set.toString());
    }
}
