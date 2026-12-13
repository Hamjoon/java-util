package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashSet;

/**
 * Fixed test for {@link SealableSet#contains(Object)}.
 *
 * The original test failed to compile because:
 *   1. {@code SealableSet} does not provide a no‑arg constructor, so the diamond operator
 *      could not infer the type arguments.
 *   2. The {@code seal()} method is defined in the {@code Sealable} interface, not directly
 *      on {@code SealableSet}.  Casting to {@code Sealable} (or calling the method via the
 *      interface) resolves this.
 *
 * This version creates a {@code SealableSet} backed by an empty {@code HashSet} and
 * invokes {@code seal()} through the {@code Sealable} interface.
 */
public class SealableSet_contains_6_STest {

    @Test
    public void testContains() {
        // 1. Create an empty SealableSet (backed by a HashSet) and verify that it does not contain any element.
        SealableSet<String> set = new SealableSet<>(new HashSet<>());
        assertFalse("Empty set should not contain \"x\"", set.contains("x"));
        assertFalse("Empty set should not contain null", set.contains(null));

        // 2. Add a few elements, including a null, and verify contains works as expected.
        set.add("alpha");
        set.add("beta");
        set.add(null);

        assertTrue("Set should contain \"alpha\"", set.contains("alpha"));
        assertTrue("Set should contain \"beta\"", set.contains("beta"));
        assertTrue("Set should contain null after it was added", set.contains(null));
        assertFalse("Set should not contain \"gamma\"", set.contains("gamma"));

        // 3. Seal the set – after sealing the set becomes immutable but contains must still work.
        ((Sealable) set).seal();

        assertTrue("Sealed set should still contain \"alpha\"", set.contains("alpha"));
        assertTrue("Sealed set should still contain null", set.contains(null));
        assertFalse("Sealed set should not contain \"delta\"", set.contains("delta"));

        // 4. Verify that attempts to modify the sealed set fail, and that the contents remain unchanged.
        try {
            set.add("delta");
            fail("Expected UnsupportedOperationException when adding to a sealed set");
        } catch (UnsupportedOperationException expected) {
            // Expected exception – do nothing.
        }

        // 5. After the failed add, the set's contents must be unchanged.
        assertFalse("Set should still not contain \"delta\" after failed add", set.contains("delta"));
    }
}
