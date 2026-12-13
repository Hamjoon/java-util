package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentSkipListSet;

import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_descendingIterator_10_STest {

    @Test
    public void testDescendingIterator() {
        // ----- Scenario 1: underlying set is non‑null -----
        // Create a normal concurrent navigable set with known ordering.
        ConcurrentSkipListSet<Integer> baseSet = new ConcurrentSkipListSet<>(Arrays.asList(1, 2, 3, 4, 5));

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(baseSet);

        // Obtain the descending iterator and collect its elements.
        Iterator<Integer> descendingIt = safeSet.descendingIterator();
        List<Integer> descendingElements = new ArrayList<>();
        while (descendingIt.hasNext()) {
            descendingElements.add(descendingIt.next());
        }

        // The iterator must return the elements in reverse (descending) order.
        assertEquals(Arrays.asList(5, 4, 3, 2, 1), descendingElements);

        // ----- Scenario 2: underlying set is null -----
        // Construct the null‑safe wrapper with a null delegate.
        // Cast the null to a Collection to disambiguate the constructor overload.
        ConcurrentNavigableSetNullSafe<Integer> nullSafeSet =
                new ConcurrentNavigableSetNullSafe<>((Collection<Integer>) null);

        // The descending iterator should be non‑null and report no elements,
        // i.e., it must behave like an empty iterator rather than throwing NPE.
        Iterator<Integer> nullDescendingIt = nullSafeSet.descendingIterator();
        assertNotNull("Iterator should never be null even when the backing set is null", nullDescendingIt);
        assertFalse("Iterator should have no elements when the backing set is null", nullDescendingIt.hasNext());
    }
}
