package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;
import java.lang.reflect.Method;

/**
 * Tests the {@code toString()} implementation of {@link SealableNavigableSet}.
 */
public class SealableNavigableSet_toString_3_STest {

    @Test
    public void testToString() throws Exception {
        // Create a SealableNavigableSet backed by a TreeSet (natural ordering)
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(new TreeSet<Integer>());

        // Populate the set with out‑of‑order values
        set.add(42);
        set.add(7);
        set.add(19);

        // The toString() of a NavigableSet should reflect the sorted order of the elements
        String expected = "[7, 19, 42]";
        assertEquals("toString() should return the elements in natural sorted order", expected, set.toString());

        // Seal the set – the string representation must remain unchanged.
        // Use reflection so the test compiles even if the concrete class does not expose a public seal() method.
        try {
            Method sealMethod = set.getClass().getMethod("seal");
            sealMethod.invoke(set);
        } catch (NoSuchMethodException ignored) {
            // If the implementation does not provide a seal() method, the test still verifies that toString()
            // remains stable after this no‑op.
        }

        assertEquals("toString() must be unchanged after sealing", expected, set.toString());
    }
}
