package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#iterator()}.
 */
public class ConcurrentNavigableSetNullSafe_iterator_8_STest {

    @Test
    public void testIterator() {
        // ----- non‑empty set -------------------------------------------------
        // Create a real ConcurrentSkipListSet (which is a ConcurrentNavigableSet)
        ConcurrentSkipListSet<String> underlying = new ConcurrentSkipListSet<>();
        underlying.add("b");
        underlying.add("a");
        underlying.add("c");

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>(underlying);

        // Obtain the iterator and collect the elements
        Iterator<String> it = wrapper.iterator();
        List<String> result = new ArrayList<>();
        while (it.hasNext()) {
            result.add(it.next());
        }

        // The iterator must return the elements in the natural order of the set
        assertThat("Iterator should return elements in sorted order", result,
                Matchers.contains("a", "b", "c"));

        // ----- empty set -----------------------------------------------------
        ConcurrentNavigableSetNullSafe<String> emptyWrapper =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // The iterator of an empty set must have no elements
        assertFalse("Iterator of an empty set should have no next element",
                emptyWrapper.iterator().hasNext());
    }
}
