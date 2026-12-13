package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.SortedSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#tailSet(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_tailSet_16_STest {

    @Test
    public void testTailSet() {
        // Create a backing concurrent navigable set and wrap it with the null‑safe wrapper.
        ConcurrentSkipListSet<Integer> backing = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<Integer> nullSafe = new ConcurrentNavigableSetNullSafe<>(backing);

        // Populate the set with a known ordered collection.
        nullSafe.add(1);
        nullSafe.add(2);
        nullSafe.add(3);
        nullSafe.add(4);
        nullSafe.add(5);

        // 1️⃣  Normal usage – request a tail set starting at an existing element.
        SortedSet<Integer> tailFromThree = nullSafe.tailSet(3);
        // The view should contain 3, 4 and 5 (the original ordering is preserved).
        assertThat(tailFromThree, Matchers.contains(3, 4, 5));

        // 2️⃣  Edge case – request a tail set with a null argument.
        // The null‑safe implementation must not throw NPE; it should return an empty set.
        SortedSet<Integer> tailFromNull = nullSafe.tailSet(null);
        assertTrue("Tail set from null should be empty", tailFromNull.isEmpty());

        // 3️⃣  Verify that the returned view is live – modifications to the original set are reflected.
        nullSafe.add(6);
        assertTrue(tailFromThree.contains(6));
        // Removing an element via the view also removes it from the original set.
        tailFromThree.remove(4);
        assertFalse(nullSafe.contains(4));
    }
}
