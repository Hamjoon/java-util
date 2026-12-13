package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.CoreMatchers.instanceOf;

import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.function.Supplier;

public class SealableNavigableSet_tailSet_25_SBTest {

    @Test
    public void testTailSet() {
        // Arrange – create a backing NavigableSet and a non‑sealed supplier
        NavigableSet<Integer> backing = new TreeSet<>();
        for (int i = 1; i <= 5; i++) {
            backing.add(i);               // [1, 2, 3, 4, 5]
        }
        Supplier<Boolean> sealedSupplier = () -> false; // never sealed
        SealableNavigableSet<Integer> sealable = new SealableNavigableSet<>(backing, sealedSupplier);

        // Act – obtain inclusive and exclusive tail sets
        NavigableSet<Integer> tailInclusive = sealable.tailSet(3, true);
        NavigableSet<Integer> tailExclusive = sealable.tailSet(3, false);

        // Assert – both results are SealableNavigableSet instances
        assertThat(tailInclusive, instanceOf(SealableNavigableSet.class));
        assertThat(tailExclusive, instanceOf(SealableNavigableSet.class));

        // Assert – correct elements are present
        assertThat(tailInclusive, Matchers.contains(3, 4, 5));
        assertThat(tailExclusive, Matchers.contains(4, 5));

        // Mutate the original backing set and verify the view updates
        backing.add(6);
        assertTrue(tailInclusive.contains(6));
        assertTrue(tailExclusive.contains(6));

        // Mutate via the tail set view and verify the backing set reflects the change
        tailInclusive.remove(4);
        assertFalse(backing.contains(4));
    }
}
