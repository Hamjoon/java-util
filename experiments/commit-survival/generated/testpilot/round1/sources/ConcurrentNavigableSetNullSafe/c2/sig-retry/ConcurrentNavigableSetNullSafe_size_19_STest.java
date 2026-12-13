package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#size()}.
 */
public class ConcurrentNavigableSetNullSafe_size_19_STest {

    @Test
    public void testSize() {
        // Case 1: underlying set is null – size() should return 0
        // The null argument is ambiguous between the Comparator and Collection constructors,
        // so we cast it explicitly to Collection to select the intended constructor.
        ConcurrentNavigableSetNullSafe<Integer> nullSafeEmpty =
                new ConcurrentNavigableSetNullSafe<Integer>((Collection<Integer>) null);
        assertEquals("Size should be 0 when the wrapped set is null", 0, nullSafeEmpty.size());

        // Case 2: underlying set contains elements – size() should reflect the wrapped set's size
        ConcurrentSkipListSet<Integer> backingSet = new ConcurrentSkipListSet<>(Arrays.asList(1, 2, 3, 4));
        ConcurrentNavigableSetNullSafe<Integer> nullSafePopulated = new ConcurrentNavigableSetNullSafe<>(backingSet);
        assertEquals("Size should match the number of elements in the wrapped set", 4, nullSafePopulated.size());

        // Verify that modifications to the backing set are reflected in the null‑safe view
        backingSet.add(5);
        assertEquals("Size should update after adding an element to the backing set", 5, nullSafePopulated.size());

        backingSet.remove(2);
        assertEquals("Size should update after removing an element from the backing set", 4, nullSafePopulated.size());
    }
}
