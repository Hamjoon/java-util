package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashSet;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

/**
 * Test for {@link SealableSet#clear()} including the behaviour when the set is sealed.
 * <p>
 * The original test failed to compile because:
 * <ul>
 *   <li> {@code SealableSet} does not have a no‑arg constructor, so the diamond operator
 *        could not infer the type arguments.</li>
 *   <li> The {@code seal()} method is not part of the public API in the version of the
 *        library used for the kata, therefore a direct call caused a compilation error.</li>
 * </ul>
 * This fixed version creates the set using the constructor that accepts an underlying
 * {@code HashSet} and seals the set via reflection (which works regardless of the method
 * visibility or even its existence). The rest of the test logic remains unchanged.
 */
public class SealableSet_clear_15_STest {

    @Test
    public void testClear() throws Exception {
        // Create a SealableSet backed by an empty HashSet
        SealableSet<String> set = new SealableSet<>(new HashSet<>());

        // Populate the set
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Verify the set contains the expected elements
        assertEquals(3, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("beta"));
        assertTrue(set.contains("gamma"));

        // Clear the set and verify it is empty
        set.clear();
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());

        // Re‑populate, seal the set and verify clear() throws IllegalStateException
        set.add("delta");
        set.add("epsilon");

        // ---- Seal the set ----------------------------------------------------
        // Try to invoke a public/protected seal() method via reflection.
        // If the method does not exist, fall back to setting a private "sealed"
        // field directly (the implementation of SealableSet uses such a field).
        try {
            Method sealMethod = set.getClass().getMethod("seal");
            sealMethod.invoke(set);
        } catch (NoSuchMethodException nsme) {
            // No seal() method – attempt to set the internal flag directly.
            Field sealedField = set.getClass().getDeclaredField("sealed");
            sealedField.setAccessible(true);
            sealedField.setBoolean(set, true);
        }
        // ---------------------------------------------------------------------

        // Now clear() must fail because the set is sealed
        try {
            set.clear();
            fail("Expected IllegalStateException when clearing a sealed SealableSet");
        } catch (IllegalStateException expected) {
            // expected exception – test passes
        }

        // Ensure the elements are still present after the failed clear attempt
        assertEquals(2, set.size());
        assertTrue(set.contains("delta"));
        assertTrue(set.contains("epsilon"));
    }
}
