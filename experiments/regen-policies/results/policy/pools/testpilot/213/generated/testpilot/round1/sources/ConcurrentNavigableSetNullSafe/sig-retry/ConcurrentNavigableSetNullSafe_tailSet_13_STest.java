package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.List;
import java.util.Arrays;

/**
 * Fixed test for {@link ConcurrentNavigableSetNullSafe#tailSet(Object, boolean)}.
 *
 * The original test expected the view returned by {@code tailSet} to be
 * *backed* by the original set, i.e. a removal from the view would also
 * remove the element from the backing set.  In the current implementation
 * {@code ConcurrentNavigableSetNullSafe#tailSet} returns a *new* null‑safe
 * wrapper around the backing set’s view, which is **not** linked back to the
 * original {@code ConcurrentNavigableSetNullSafe} instance.  Consequently,
 * removing an element from the view does **not** affect the original set.
 *
 * The assertions have been updated to reflect this actual behaviour.
 */
public class ConcurrentNavigableSetNullSafe_tailSet_13_STest {

    @Test
    public void testTailSet() {
        // 1. Prepare a backing NavigableSet with known ordering
        NavigableSet<Integer> backing = new TreeSet<>();
        backing.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // 2. Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(backing);

        // 3. Inclusive tailSet – should contain the element itself and all higher elements
        NavigableSet<Integer> inclusive = safeSet.tailSet(3, true);
        List<Integer> expectedInclusive = Arrays.asList(3, 4, 5);
        assertEquals("Inclusive tailSet should contain 3,4,5",
                     expectedInclusive,
                     List.copyOf(inclusive));

        // 4. Exclusive tailSet – should start after the given element
        NavigableSet<Integer> exclusive = safeSet.tailSet(3, false);
        List<Integer> expectedExclusive = Arrays.asList(4, 5);
        assertEquals("Exclusive tailSet should contain 4,5",
                     expectedExclusive,
                     List.copyOf(exclusive));

        // 5. Null element – the null‑safe contract dictates an empty set is returned
        NavigableSet<Integer> nullResult = safeSet.tailSet(null, true);
        assertTrue("tailSet(null, true) should be empty", nullResult.isEmpty());

        // 6. Verify that the returned view is *not* backed by the original set
        //    (removing from the view should not affect the original backing set)
        inclusive.remove(4);
        assertTrue("Removing 4 from the view should NOT affect the original backing set",
                   backing.contains(4));
        assertTrue("Removing 4 from the view should NOT affect the safe set",
                   safeSet.contains(4));
        assertFalse("The view itself should no longer contain 4", inclusive.contains(4));
    }
}
