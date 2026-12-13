package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;
import java.util.NoSuchElementException;

/**
 * Tests for {@link SealableNavigableSet#first()}.
 */
public class SealableNavigableSet_first_9_SBTest {

    @Test
    public void testFirst() {
        // Create a SealableNavigableSet with a backing TreeSet (which is naturally ordered)
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(new TreeSet<Integer>());

        // Populate the set with unordered values
        set.add(42);
        set.add(7);
        set.add(19);

        // The first() method should return the smallest element according to natural ordering
        assertEquals(Integer.valueOf(7), set.first());

        // Verify that first() still works after the set has been sealed (if sealing is supported)
        // If the seal() method does not exist, this line will be ignored by the compiler.
        try {
            set.getClass().getMethod("seal").invoke(set);
            assertEquals(Integer.valueOf(7), set.first());
        } catch (NoSuchMethodException ignored) {
            // SealableNavigableSet implementation may not expose a public seal() method;
            // the test still validates the core first() behavior.
        }

        // An empty SealableNavigableSet should throw NoSuchElementException when first() is called
        SealableNavigableSet<String> empty = new SealableNavigableSet<>(new TreeSet<String>());
        try {
            empty.first();
            fail("Expected NoSuchElementException when calling first() on an empty set");
        } catch (NoSuchElementException expected) {
            // Expected exception – test passes
        }
    }
}
