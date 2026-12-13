package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link SealableNavigableSet#retainAll(Collection)}.
 * The test covers the normal mutable behaviour and the
 * exception that is thrown when the set has been sealed.
 */
public class SealableNavigableSet_retainAll_31_STest {

    @Test
    public void testRetainAll() {
        // -----------------------------------------------------------------
        // 1. Normal (un‑sealed) operation
        // -----------------------------------------------------------------
        // Explicitly specify the generic type argument to avoid inference issues
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>();
        // populate the set
        set.addAll(Arrays.asList(1, 2, 3));

        // retain only 2, 3 and a value that is not present (4)
        Collection<Integer> toRetain = Arrays.asList(2, 3, 4);
        boolean changed = set.retainAll(toRetain);

        // retainAll must report that the set changed (1 was removed)
        assertTrue("retainAll should return true when the set is modified", changed);
        // the resulting contents must be exactly 2 and 3
        assertThat(set, Matchers.containsInAnyOrder(2, 3));

        // -----------------------------------------------------------------
        // 2. Sealed operation – retainAll must fail
        // -----------------------------------------------------------------
        set.seal(); // make the set immutable

        try {
            // any attempt to modify the sealed set must throw IllegalStateException
            set.retainAll(Arrays.asList(2));
            fail("Expected IllegalStateException when calling retainAll on a sealed set");
        } catch (IllegalStateException expected) {
            // expected path – nothing to do
            assertThat(expected.getMessage(), Matchers.containsString("sealed"));
        }

        // Verify that the set content has not changed after the failed call
        assertThat(set, Matchers.containsInAnyOrder(2, 3));
    }
}
