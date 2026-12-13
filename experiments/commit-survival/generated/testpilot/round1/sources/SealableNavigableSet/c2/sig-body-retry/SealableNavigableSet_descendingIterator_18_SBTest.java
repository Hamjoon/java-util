package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class SealableNavigableSet_descendingIterator_18_SBTest {

    @Test
    public void testDescendingIterator() {
        // Prepare a backing NavigableSet with known order
        NavigableSet<Integer> backing = new TreeSet<>(Arrays.asList(1, 2, 3, 4));

        // Wrap it with the sealable implementation (explicit generic constructor)
        SealableNavigableSet<Integer> sealableSet = new SealableNavigableSet<Integer>(backing);

        // 1. Verify that the iterator returns elements in descending order
        Iterator<Integer> descending = sealableSet.descendingIterator();
        List<Integer> observed = new ArrayList<>();
        while (descending.hasNext()) {
            observed.add(descending.next());
        }
        assertEquals(Arrays.asList(4, 3, 2, 1), observed);

        // 2. Verify that remove works while the set is not sealed
        descending = sealableSet.descendingIterator();
        assertTrue(descending.hasNext());
        Integer first = descending.next(); // should be 4
        descending.remove();                // remove 4
        assertFalse(sealableSet.contains(first));
        assertEquals(3, sealableSet.size());

        // 3. Seal the set and ensure the iterator respects the seal on remove()
        ((Sealable) sealableSet).seal(); // make the set immutable

        descending = sealableSet.descendingIterator();
        assertTrue(descending.hasNext());
        descending.next(); // advance to first element (now 3)

        try {
            descending.remove();
            fail("Expected an exception when removing from a sealed set");
        } catch (Exception e) {
            // The concrete implementation may throw IllegalStateException or
            // UnsupportedOperationException – both are acceptable for this test.
            assertTrue(e instanceof IllegalStateException || e instanceof UnsupportedOperationException);
        }
    }
}
