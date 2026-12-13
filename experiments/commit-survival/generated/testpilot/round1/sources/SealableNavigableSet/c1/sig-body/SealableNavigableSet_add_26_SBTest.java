package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests the {@code add(E)} method of {@link SealableNavigableSet}.
 * The test verifies normal addition, duplicate handling, and the
 * exception thrown when the set is sealed.
 */
public class SealableNavigableSet_add_26_SBTest {

    @Test
    public void testAdd() {
        // Arrange – create a backing NavigableSet and wrap it.
        NavigableSet<Integer> backing = new TreeSet<>();
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(backing);

        // Act & Assert – normal (un‑sealed) behaviour.
        assertTrue("First insertion of 1 should succeed", set.add(1));
        assertFalse("Second insertion of the same element should return false", set.add(1));

        // Seal the set – after this point any mutating operation must fail.
        set.seal();   // assumes the public seal() method exists

        // Act & Assert – adding after sealing must throw IllegalStateException.
        try {
            set.add(2);
            fail("Expected IllegalStateException when adding to a sealed set");
        } catch (IllegalStateException expected) {
            // Expected path – test passes.
        }
    }
}
