package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.NavigableSet;
import java.util.Set;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#tailSet(Object, boolean)}.
 */
public class ConcurrentNavigableSetNullSafe_tailSet_13_SBUTest {

    @Test
    public void testTailSet() {
        // Arrange – create a set containing null and several integers
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 3, 5, 7, null));

        // Act – inclusive tailSet starting at 5
        NavigableSet<Integer> inclusive = set.tailSet(5, true);
        // Act – exclusive tailSet starting at 5
        NavigableSet<Integer> exclusive = set.tailSet(5, false);
        // Act – tailSet starting at null (the smallest possible element in this implementation)
        NavigableSet<Integer> fromNull = set.tailSet(null, true);

        // Assert – verify the returned sets contain the expected elements
        assertThat(inclusive, containsInAnyOrder(5, 7, null));
        assertThat(exclusive, containsInAnyOrder(7, null));
        // Disambiguate the overloaded `contains` method by casting the null literal
        assertThat(fromNull, contains((Integer) null));

        // Assert – the returned sets are new instances, not the original set
        assertNotSame(set, inclusive);
        assertNotSame(set, exclusive);
        assertNotSame(set, fromNull);

        // Assert – the returned sets are also instances of ConcurrentNavigableSetNullSafe
        assertTrue(inclusive instanceof ConcurrentNavigableSetNullSafe);
        assertTrue(exclusive instanceof ConcurrentNavigableSetNullSafe);
        assertTrue(fromNull instanceof ConcurrentNavigableSetNullSafe);

        // Additional sanity check – modifications to the tail set are reflected in the original set
        inclusive.remove(5);
        assertFalse(set.contains(5));
        assertTrue(set.contains(7));
        assertTrue(set.contains(null));

        // Clean‑up – ensure the original set still behaves correctly after the mutation
        Set<Integer> expectedRemaining = Set.of(1, 3, 7, null);
        assertThat(set, containsInAnyOrder(expectedRemaining.toArray()));
    }
}
