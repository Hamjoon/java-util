package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#descendingIterator()}.
 */
public class ConcurrentNavigableSetNullSafe_descendingIterator_10_STest {

    @Test
    public void testDescendingIterator() {
        // -----------------------------------------------------------------
        // 1) Normal usage – verify that the iterator returns elements in
        //    descending order of the underlying set.
        // -----------------------------------------------------------------
        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>();
        safeSet.add(10);
        safeSet.add(30);
        safeSet.add(20);
        safeSet.add(40);

        Iterator<Integer> descIter = safeSet.descendingIterator();
        List<Integer> actualOrder = new ArrayList<>();
        while (descIter.hasNext()) {
            actualOrder.add(descIter.next());
        }

        // The underlying set is a NavigableSet, so its natural order is
        // 10,20,30,40.  The descending iterator must therefore produce
        // 40,30,20,10.
        List<Integer> expectedOrder = List.of(40, 30, 20, 10);
        assertThat("Descending iterator should return elements in reverse order",
                actualOrder, Matchers.equalTo(expectedOrder));

        // -----------------------------------------------------------------
        // 2) Null‑safe usage – construct the wrapper with a null backing set.
        //    The descending iterator must behave like an empty iterator
        //    (hasNext() == false, next() throws NoSuchElementException).
        // -----------------------------------------------------------------
        NavigableSet<String> nullBacking = null;
        ConcurrentNavigableSetNullSafe<String> nullSafeSet =
                new ConcurrentNavigableSetNullSafe<>(nullBacking);

        Iterator<String> nullDescIter = nullSafeSet.descendingIterator();
        assertFalse("Iterator over a null‑backed set should have no elements", nullDescIter.hasNext());

        // Verify that calling next() throws the expected exception.
        try {
            nullDescIter.next();
            fail("Calling next() on an empty iterator should throw NoSuchElementException");
        } catch (java.util.NoSuchElementException expected) {
            // expected path
        }
    }
}
