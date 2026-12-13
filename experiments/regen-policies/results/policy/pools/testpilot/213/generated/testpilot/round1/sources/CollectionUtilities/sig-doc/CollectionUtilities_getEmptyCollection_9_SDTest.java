package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CollectionUtilities_getEmptyCollection_9_SDTest {

    @Test
    public void testGetEmptyCollection() {
        // ----- Prepare collections of different runtime types -----
        List<Integer> list = new ArrayList<>();
        Set<Integer> set = new HashSet<>();
        NavigableSet<Integer> navigableSet = new TreeSet<>();
        // SortedSet that is NOT a NavigableSet
        SortedSet<Integer> sortedSet = Collections.unmodifiableSortedSet(new TreeSet<>());

        // ----- Verify that the returned empty collection matches the expected singleton -----
        Collection<Integer> emptyList = CollectionUtilities.getEmptyCollection(list);
        Collection<Integer> emptySet = CollectionUtilities.getEmptyCollection(set);
        Collection<Integer> emptyNavigableSet = CollectionUtilities.getEmptyCollection(navigableSet);
        Collection<Integer> emptySortedSet = CollectionUtilities.getEmptyCollection(sortedSet);

        assertSame("Empty list should be Collections.emptyList()", Collections.emptyList(), emptyList);
        assertSame("Empty set should be Collections.emptySet()", Collections.emptySet(), emptySet);
        assertSame("Empty navigable set should be Collections.emptyNavigableSet()", Collections.emptyNavigableSet(), emptyNavigableSet);
        assertSame("Empty sorted set should be Collections.emptySortedSet()", Collections.emptySortedSet(), emptySortedSet);

        // ----- Verify immutability – each returned collection must throw UnsupportedOperationException on modification -----
        for (Collection<Integer> col : Arrays.asList(emptyList, emptySet, emptyNavigableSet, emptySortedSet)) {
            try {
                col.add(1);
                fail("Expected UnsupportedOperationException when adding to " + col.getClass().getSimpleName());
            } catch (UnsupportedOperationException expected) {
                // expected
            }
        }

        // ----- Verify null handling – should throw NullPointerException with a non‑empty message -----
        try {
            CollectionUtilities.getEmptyCollection(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException npe) {
            assertThat("Exception message should be informative", npe.getMessage(), not(isEmptyOrNullString()));
        }
    }
}
