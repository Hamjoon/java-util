package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;

/**
 * Tests the {@code toString()} implementation of {@link SealableNavigableSet}.
 */
public class SealableNavigableSet_toString_3_STest {

    @Test
    public void testToString() {
        // Create a SealableNavigableSet backed by a TreeSet (natural ordering)
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(new TreeSet<>());

        // Populate the set with out‑of‑order values
        set.add(42);
        set.add(7);
        set.add(19);

        // The toString() of a NavigableSet should reflect the sorted order of the elements
        String expected = "[7, 19, 42]";
        assertEquals("toString() should return the elements in natural sorted order", expected, set.toString());

        // Seal the set – the string representation must remain unchanged
        set.seal();   // SealableNavigableSet provides a seal() method
        assertEquals("toString() must be unchanged after sealing", expected, set.toString());
    }
}
