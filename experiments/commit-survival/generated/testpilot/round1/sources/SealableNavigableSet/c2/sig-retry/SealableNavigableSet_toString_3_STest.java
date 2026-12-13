package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.TreeSet;

/**
 * Test that {@link SealableNavigableSet#toString()} returns the elements in their natural (sorted) order.
 * The test also attempts to invoke a {@code seal()} method via reflection – if the method exists it
 * should not affect the string representation; if it does not exist the test simply skips that step.
 */
public class SealableNavigableSet_toString_3_STest {

    @Test
    public void testToString() throws Exception {
        // Create a SealableNavigableSet backed by a TreeSet (which provides natural ordering)
        SealableNavigableSet<String> set = new SealableNavigableSet<>(new TreeSet<String>());

        // Populate the set with out‑of‑order elements
        set.add("b");
        set.add("a");
        set.add("c");

        // The toString() of a NavigableSet should reflect the sorted order of its elements
        assertEquals("[a, b, c]", set.toString());

        // Attempt to seal the set – use reflection so the test compiles even if the method is absent
        try {
            set.getClass().getMethod("seal").invoke(set);
        } catch (NoSuchMethodException ignored) {
            // The SealableNavigableSet implementation does not provide a seal() method;
            // this is acceptable for the purpose of this test.
        }

        // The string representation must remain unchanged after sealing (or after the no‑op above)
        assertEquals("[a, b, c]", set.toString());
    }
}
