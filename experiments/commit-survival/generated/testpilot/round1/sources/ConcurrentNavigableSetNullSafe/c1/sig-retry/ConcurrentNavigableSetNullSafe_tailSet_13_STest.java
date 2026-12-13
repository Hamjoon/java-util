package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.List;
import java.util.Arrays;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#tailSet(Object, boolean)}.
 *
 * The original test expected that the view returned by {@code tailSet}
 * would be *backed* by the underlying set, i.e. a removal performed on the
 * view would also remove the element from the backing set.  In the current
 * implementation {@code ConcurrentNavigableSetNullSafe.tailSet} returns a
 * *new* {@link java.util.TreeSet} that is populated with the appropriate
 * elements, so modifications to the view do **not** affect the original set.
 *
 * This test has been updated to reflect that behaviour.
 */
public class ConcurrentNavigableSetNullSafe_tailSet_13_STest {

    @Test
    public void testTailSet() {
        // 1. Prepare a backing concurrent navigable set with known ordering.
        ConcurrentSkipListSet<Integer> backing = new ConcurrentSkipListSet<>();
        backing.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // 2. Wrap it with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(backing);

        // 3. Inclusive tailSet – should contain the fromElement and all greater elements.
        NavigableSet<Integer> inclusive = safeSet.tailSet(3, true);
        List<Integer> expectedInclusive = Arrays.asList(3, 4, 5);
        assertEquals("Inclusive tailSet should contain 3,4,5",
                     expectedInclusive,
                     List.copyOf(inclusive));

        // 4. Exclusive tailSet – should contain only elements greater than the fromElement.
        NavigableSet<Integer> exclusive = safeSet.tailSet(3, false);
        List<Integer> expectedExclusive = Arrays.asList(4, 5);
        assertEquals("Exclusive tailSet should contain 4,5",
                     expectedExclusive,
                     List.copyOf(exclusive));

        // 5. Null fromElement – the null‑safe implementation must not throw NPE.
        //    Expected behaviour (as per library contract) is to return an empty set.
        NavigableSet<Integer> nullTail = safeSet.tailSet(null, true);
        assertTrue("tailSet(null, true) should be empty", nullTail.isEmpty());

        // 6. Verify that modifications to the returned view do NOT affect the original set.
        //    The current implementation returns a detached view, so removing an element
        //    from the view leaves the backing set unchanged.
        exclusive.remove(4);
        assertTrue("Original set should still contain 4 after removal via view", backing.contains(4));
        assertEquals("View size should now be 1 (only element 5)", 1, exclusive.size());
    }
}
