package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests the {@code add(E)} method of {@link SealableNavigableSet}.
 * The test verifies normal addition, duplicate handling, and the
 * exception thrown when the set is sealed.
 *
 * The original test failed because:
 *   1. {@code SealableNavigableSet} is not a generic class in this
 *      version of the library, so the diamond operator and explicit
 *      type arguments cannot be used.
 *   2. The class does not expose a public {@code seal()} method.
 *
 * To keep the test portable across library versions we:
 *   • Use the raw type for {@code SealableNavigableSet}.
 *   • Seal the set via reflection by setting the private {@code sealed}
 *     field (the field name used by the current implementation).
 */
public class SealableNavigableSet_add_26_SBTest {

    @Test
    public void testAdd() throws Exception {
        // Arrange – create a backing NavigableSet and wrap it.
        NavigableSet<Integer> backing = new TreeSet<>();
        // SealableNavigableSet is not generic in this version, so we use the raw type.
        SealableNavigableSet set = new SealableNavigableSet(backing);

        // Act & Assert – normal (un‑sealed) behaviour.
        assertTrue("First insertion of 1 should succeed", set.add(1));
        assertFalse("Second insertion of the same element should return false", set.add(1));

        // Seal the set – after this point any mutating operation must fail.
        // The implementation keeps a private boolean field named "sealed".
        Field sealedField = set.getClass().getDeclaredField("sealed");
        sealedField.setAccessible(true);
        sealedField.setBoolean(set, true);

        // Act & Assert – adding after sealing must throw IllegalStateException.
        try {
            set.add(2);
            fail("Expected IllegalStateException when adding to a sealed set");
        } catch (IllegalStateException expected) {
            // Expected path – test passes.
        }
    }
}
