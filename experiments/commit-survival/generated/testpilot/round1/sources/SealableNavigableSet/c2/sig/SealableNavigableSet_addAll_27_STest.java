package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;
import java.util.NoSuchElementException;

/**
 * Tests for {@link SealableNavigableSet#addAll(Collection)}.
 */
public class SealableNavigableSet_addAll_27_STest {

    @Test
    public void testAddAll() {
        // 1. Normal addition – the method should return true and the set should contain all elements.
        SealableNavigableSet<String> set = new SealableNavigableSet<>();
        Collection<String> firstBatch = Arrays.asList("alpha", "beta", "gamma");
        boolean changed = set.addAll(firstBatch);
        assertTrue("addAll should report a change when new elements are added", changed);
        assertEquals("Set size should match number of distinct added elements", 3, set.size());
        assertTrue("Set must contain 'alpha'", set.contains("alpha"));
        assertTrue("Set must contain 'beta'", set.contains("beta"));
        assertTrue("Set must contain 'gamma'", set.contains("gamma"));

        // 2. Adding a collection that does not introduce new elements – should return false.
        Collection<String> duplicateBatch = Arrays.asList("alpha", "beta");
        boolean notChanged = set.addAll(duplicateBatch);
        assertFalse("addAll should report no change when collection adds no new elements", notChanged);
        assertEquals("Set size must remain unchanged after adding duplicates", 3, set.size());

        // 3. After sealing the set, any attempt to modify it must throw IllegalStateException.
        set.seal(); // make the set immutable
        try {
            set.addAll(Arrays.asList("delta"));
            fail("addAll on a sealed set must throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // expected path – nothing to do
        }

        // 4. Verify that the set is still immutable – other mutating operations also fail.
        try {
            set.add("epsilon");
            fail("add on a sealed set must throw IllegalStateException");
        } catch (IllegalStateException ignored) { }

        // 5. Ensure the original elements are still present and no new elements were added.
        assertEquals("Sealed set must retain original size", 3, set.size());
        assertTrue("Sealed set must still contain 'alpha'", set.contains("alpha"));
        assertTrue("Sealed set must still contain 'beta'", set.contains("beta"));
        assertTrue("Sealed set must still contain 'gamma'", set.contains("gamma"));
    }
}
