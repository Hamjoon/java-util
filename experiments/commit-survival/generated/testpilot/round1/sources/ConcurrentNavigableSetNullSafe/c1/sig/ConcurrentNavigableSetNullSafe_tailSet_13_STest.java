package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#tailSet(Object, boolean)}.
 */
public class ConcurrentNavigableSetNullSafe_tailSet_13_STest {

    @Test
    public void testTailSet() {
        // Prepare a backing concurrent navigable set with known ordering.
        ConcurrentSkipListSet<Integer> backing = new ConcurrentSkipListSet<>();
        backing.add(1);
        backing.add(2);
        backing.add(3);
        backing.add(4);
        backing.add(5);

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(backing);

        // 1. Inclusive tailSet – should contain the fromElement and all greater elements.
        NavigableSet<Integer> inclusive = safeSet.tailSet(3, true);
        assertEquals("Inclusive tailSet should contain 3,4,5", 
                     java.util.Arrays.asList(3, 4, 5), 
                     java.util.List.copyOf(inclusive));

        // 2. Exclusive tailSet – should contain only elements greater than the fromElement.
        NavigableSet<Integer> exclusive = safeSet.tailSet(3, false);
        assertEquals("Exclusive tailSet should contain 4,5", 
                     java.util.Arrays.asList(4, 5), 
                     java.util.List.copyOf(exclusive));

        // 3. Null fromElement – the null‑safe implementation must not throw NPE.
        //    Expected behaviour (as per library contract) is to return an empty set.
        NavigableSet<Integer> nullTail = safeSet.tailSet(null, true);
        assertTrue("tailSet(null, true) should be empty", nullTail.isEmpty());

        // 4. Verify that modifications to the returned view affect the original set.
        exclusive.remove(4);
        assertFalse("Original set should no longer contain 4 after removal via view", backing.contains(4));
        assertEquals("View size should now be 1 (only element 5)", 1, exclusive.size());
    }
}
