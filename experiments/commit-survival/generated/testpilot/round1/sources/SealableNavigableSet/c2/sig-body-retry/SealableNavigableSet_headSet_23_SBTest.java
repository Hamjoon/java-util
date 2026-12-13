package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.Arrays;
import java.util.function.BooleanSupplier;

/**
 * Tests the {@code headSet(E toElement, boolean inclusive)} method of {@link SealableNavigableSet}.
 */
public class SealableNavigableSet_headSet_23_SBTest {

    @Test
    public void testHeadSet() {
        // --------------------------------------------------------------------
        // 1. Prepare a mutable backing NavigableSet with known elements.
        // --------------------------------------------------------------------
        NavigableSet<Integer> backing = new TreeSet<>();
        backing.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // --------------------------------------------------------------------
        // 2. Create a mock BooleanSupplier that initially reports "not sealed".
        // --------------------------------------------------------------------
        BooleanSupplier sealedSupplier = Mockito.mock(BooleanSupplier.class);
        Mockito.when(sealedSupplier.getAsBoolean()).thenReturn(false);

        // --------------------------------------------------------------------
        // 3. Wrap the backing set with SealableNavigableSet.
        // --------------------------------------------------------------------
        // Explicit generic type argument is required to avoid type‑inference issues.
        SealableNavigableSet<Integer> sealedSet = new SealableNavigableSet<Integer>(backing, sealedSupplier);

        // --------------------------------------------------------------------
        // 4. Obtain an inclusive headSet and verify its type and contents.
        // --------------------------------------------------------------------
        NavigableSet<Integer> headInclusive = sealedSet.headSet(4, true);
        assertTrue("headSet should be a SealableNavigableSet", headInclusive instanceof SealableNavigableSet);
        assertThat("Inclusive headSet should contain 1,2,3,4", headInclusive,
                Matchers.containsInAnyOrder(1, 2, 3, 4));

        // --------------------------------------------------------------------
        // 5. Mutate the headSet (allowed because the set is not sealed) and
        //    verify that the mutation is reflected in the original set.
        // --------------------------------------------------------------------
        headInclusive.add(0);
        assertTrue("Backing set should contain the newly added element", backing.contains(0));
        assertTrue("Sealable set should reflect the newly added element", sealedSet.contains(0));

        // --------------------------------------------------------------------
        // 6. Switch the supplier to report "sealed" and obtain a new headSet.
        // --------------------------------------------------------------------
        Mockito.when(sealedSupplier.getAsBoolean()).thenReturn(true);
        NavigableSet<Integer> headExclusive = sealedSet.headSet(3, false);
        assertTrue("headSet should still be a SealableNavigableSet after sealing", headExclusive instanceof SealableNavigableSet);

        // --------------------------------------------------------------------
        // 7. Verify that any mutating operation now throws UnsupportedOperationException.
        // --------------------------------------------------------------------
        try {
            headExclusive.add(-1);
            fail("Expected UnsupportedOperationException when adding to a sealed headSet");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        try {
            headExclusive.remove(1);
            fail("Expected UnsupportedOperationException when removing from a sealed headSet");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
