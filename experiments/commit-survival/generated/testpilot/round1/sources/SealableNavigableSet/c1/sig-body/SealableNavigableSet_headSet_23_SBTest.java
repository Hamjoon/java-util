package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.function.Supplier;

/**
 * Tests for {@link SealableNavigableSet#headSet(Object, boolean)}.
 */
public class SealableNavigableSet_headSet_23_SBTest {

    @Test
    public void testHeadSet() {
        // ----- arrange -------------------------------------------------------
        // Base mutable NavigableSet with known ordering
        TreeSet<Integer> base = new TreeSet<>();
        base.add(1);
        base.add(2);
        base.add(3);
        base.add(4);
        base.add(5);

        // Mock a sealed‑supplier that always reports "not sealed"
        @SuppressWarnings("unchecked")
        Supplier<Boolean> sealedSupplier = (Supplier<Boolean>) Mockito.mock(Supplier.class);
        Mockito.when(sealedSupplier.get()).thenReturn(false);

        // Wrap the base set with SealableNavigableSet
        SealableNavigableSet<Integer> sealedSet = new SealableNavigableSet<>(base, sealedSupplier);

        // ----- act -----------------------------------------------------------
        // Request a headSet that includes the element 4 (inclusive)
        NavigableSet<Integer> headInclusive = sealedSet.headSet(4, true);
        // Request a headSet that excludes the element 4 (exclusive)
        NavigableSet<Integer> headExclusive = sealedSet.headSet(4, false);

        // ----- assert --------------------------------------------------------
        // The returned sets should be instances of SealableNavigableSet
        assertTrue("headInclusive should be a SealableNavigableSet",
                headInclusive instanceof SealableNavigableSet);
        assertTrue("headExclusive should be a SealableNavigableSet",
                headExclusive instanceof SealableNavigableSet);

        // Verify contents for inclusive case: 1,2,3,4
        assertThat(headInclusive, Matchers.contains(1, 2, 3, 4));
        // Verify contents for exclusive case: 1,2,3
        assertThat(headExclusive, Matchers.contains(1, 2, 3));

        // Modifying the head set must affect the underlying set because it is a view
        headInclusive.add(0);
        assertTrue("Underlying set should contain the newly added element 0",
                base.contains(0));
        assertTrue("headInclusive should reflect the newly added element 0",
                headInclusive.contains(0));

        // Removing an element via the head set must also be reflected upstream
        headExclusive.remove(2);
        assertFalse("Underlying set should no longer contain 2 after removal via headExclusive",
                base.contains(2));
        assertFalse("headExclusive should no longer contain 2 after removal",
                headExclusive.contains(2));

        // Ensure that the original sealedSet still reflects all current elements
        assertThat(sealedSet, Matchers.contains(0, 1, 3, 4, 5));
    }
}
