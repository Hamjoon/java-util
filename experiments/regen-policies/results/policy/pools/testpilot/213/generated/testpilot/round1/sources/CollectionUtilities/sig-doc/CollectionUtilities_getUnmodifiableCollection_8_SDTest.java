package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CollectionUtilities_getUnmodifiableCollection_8_SDTest {

    @Test
    public void testGetUnmodifiableCollection() {
        // ----- 1. NavigableSet (TreeSet) -----
        NavigableSet<String> navSet = new TreeSet<>(Arrays.asList("A", "B", "C"));
        Collection<String> unmodNav = CollectionUtilities.getUnmodifiableCollection(navSet);
        // Should still be a NavigableSet
        assertThat(unmodNav, instanceOf(NavigableSet.class));
        // Modifications must fail
        try {
            ((NavigableSet<String>) unmodNav).add("D");
            fail("Expected UnsupportedOperationException for NavigableSet");
        } catch (UnsupportedOperationException ignored) { }

        // ----- 2. Set (HashSet) -----
        Set<Integer> hashSet = new HashSet<>(Arrays.asList(1, 2, 3));
        Collection<Integer> unmodSet = CollectionUtilities.getUnmodifiableCollection(hashSet);
        assertThat(unmodSet, instanceOf(Set.class));
        try {
            ((Set<Integer>) unmodSet).remove(1);
            fail("Expected UnsupportedOperationException for Set");
        } catch (UnsupportedOperationException ignored) { }

        // ----- 3. List (ArrayList) -----
        List<String> arrayList = new ArrayList<>(Arrays.asList("x", "y"));
        Collection<String> unmodList = CollectionUtilities.getUnmodifiableCollection(arrayList);
        assertThat(unmodList, instanceOf(List.class));
        try {
            ((List<String>) unmodList).add("z");
            fail("Expected UnsupportedOperationException for List");
        } catch (UnsupportedOperationException ignored) { }

        // ----- 4. Generic Collection (ArrayDeque) -----
        Collection<Double> deque = new ArrayDeque<>(Arrays.asList(1.1, 2.2));
        Collection<Double> unmodColl = CollectionUtilities.getUnmodifiableCollection(deque);
        // Not a List or Set, so only guarantee is Collection
        assertThat(unmodColl, instanceOf(Collection.class));
        try {
            unmodColl.add(3.3);
            fail("Expected UnsupportedOperationException for generic Collection");
        } catch (UnsupportedOperationException ignored) { }

        // ----- 5. Null handling -----
        try {
            CollectionUtilities.getUnmodifiableCollection(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException e) {
            // expected – optionally verify message contains the word "null"
            assertThat(e.getMessage(), containsString("null"));
        }
    }
}
