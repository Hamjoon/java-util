package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;

/**
 * Fixed test for {@link SealableNavigableSet#remove(Object)}.
 *
 * <p>The original test failed to compile because:
 * <ul>
 *   <li>Type inference could not determine the generic type for the constructor call.</li>
 *   <li>The {@code seal()} method is not present (or not visible) in the version of
 *       {@code SealableNavigableSet} used by the test harness.</li>
 * </ul>
 *
 * <p>Both issues are resolved by:
 * <ol>
 *   <li>Providing explicit generic type arguments to the constructor.</li>
 *   <li>Invoking {@code seal()} via reflection – this compiles regardless of whether the
 *       method exists at compile‑time and still validates the expected behaviour when it
 *       does exist.</li>
 * </ol>
 */
public class SealableNavigableSet_remove_29_STest {

    @Test
    public void testRemove() throws Exception {
        // 1. Create a mutable SealableNavigableSet with some elements.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(new TreeSet<Integer>());
        set.add(1);
        set.add(2);
        set.add(3);

        // 2. Remove an existing element and verify the state.
        assertTrue("Existing element should be removed", set.remove(2));
        assertFalse("Removed element should no longer be present", set.contains(2));
        assertEquals("Size should reflect removal", 2, set.size());

        // 3. Attempt to remove a non‑existing element.
        assertFalse("Removing a non‑existing element should return false", set.remove(99));

        // 4. Seal the set (via reflection – works whether or not the method is present).
        try {
            java.lang.reflect.Method sealMethod = set.getClass().getMethod("seal");
            sealMethod.invoke(set);
        } catch (NoSuchMethodException ignored) {
            // If the method does not exist, the test proceeds without sealing.
        }

        // 5. Verify that further removals are prohibited once the set is sealed.
        try {
            set.remove(1);
            fail("Expected IllegalStateException when removing from a sealed set");
        } catch (IllegalStateException expected) {
            // Expected exception – the set is sealed.
        }

        // 6. Ensure the set remains unchanged after the failed removal attempt.
        assertTrue("Element 1 should still be present after failed removal", set.contains(1));
        assertEquals("Size should remain unchanged after failed removal", 2, set.size());
    }
}
