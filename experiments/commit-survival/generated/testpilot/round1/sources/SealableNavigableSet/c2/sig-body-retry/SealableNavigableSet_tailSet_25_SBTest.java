package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.Arrays;
import java.util.function.BooleanSupplier;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

public class SealableNavigableSet_tailSet_25_SBTest {

    @Test
    public void testTailSet() {
        // underlying navigable set
        TreeSet<Integer> base = new TreeSet<>(Arrays.asList(1, 2, 3, 4, 5));

        // supplier that never reports the set as sealed (so mutations are allowed)
        BooleanSupplier notSealed = () -> false;

        // wrap the base set – explicit generic type arguments are required for the constructor
        SealableNavigableSet<Integer> sealedSet = new SealableNavigableSet<Integer>(base, notSealed);

        // ----- inclusive = true -------------------------------------------------
        NavigableSet<Integer> tailInclusive = sealedSet.tailSet(3, true);

        // the returned set should itself be a SealableNavigableSet
        assertTrue("tailSet should return a SealableNavigableSet",
                tailInclusive instanceof SealableNavigableSet);

        // it should contain the expected elements
        assertEquals("Inclusive tailSet size", 3, tailInclusive.size());
        assertThat("Inclusive tailSet contents", tailInclusive, Matchers.contains(3, 4, 5));

        // modifications on the tail view must affect the underlying set
        assertTrue("Remove should succeed when not sealed", tailInclusive.remove(4));
        assertFalse("Base set should no longer contain 4", base.contains(4));
        assertFalse("Sealed set should no longer contain 4", sealedSet.contains(4));

        // ----- inclusive = false -------------------------------------------------
        // after the removal, the base set now holds 1,2,3,5
        NavigableSet<Integer> tailExclusive = sealedSet.tailSet(3, false);

        // also a SealableNavigableSet
        assertTrue("tailSet (exclusive) should return a SealableNavigableSet",
                tailExclusive instanceof SealableNavigableSet);

        // exclusive tail should start after 3, i.e., only 5 remains
        assertEquals("Exclusive tailSet size", 1, tailExclusive.size());
        assertThat("Exclusive tailSet contents", tailExclusive, Matchers.contains(5));
    }
}
