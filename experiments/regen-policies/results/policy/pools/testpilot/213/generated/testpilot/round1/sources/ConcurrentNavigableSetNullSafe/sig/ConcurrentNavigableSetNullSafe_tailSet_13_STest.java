package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;

public class ConcurrentNavigableSetNullSafe_tailSet_13_STest {

    @Test
    public void testTailSet() {
        // Prepare a backing NavigableSet with known ordering
        NavigableSet<Integer> backing = new TreeSet<>();
        backing.add(1);
        backing.add(2);
        backing.add(3);
        backing.add(4);
        backing.add(5);

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(backing);

        // 1. Inclusive tailSet – should contain the element itself and all higher elements
        NavigableSet<Integer> inclusive = safeSet.tailSet(3, true);
        assertEquals("Inclusive tailSet should contain 3,4,5", 
                     java.util.Arrays.asList(3, 4, 5), 
                     java.util.List.copyOf(inclusive));

        // 2. Exclusive tailSet – should start after the given element
        NavigableSet<Integer> exclusive = safeSet.tailSet(3, false);
        assertEquals("Exclusive tailSet should contain 4,5", 
                     java.util.Arrays.asList(4, 5), 
                     java.util.List.copyOf(exclusive));

        // 3. Null element – the null‑safe contract dictates an empty set is returned
        NavigableSet<Integer> nullResult = safeSet.tailSet(null, true);
        assertTrue("tailSet(null, true) should be empty", nullResult.isEmpty());

        // 4. Verify that the returned view is still backed by the original set
        inclusive.remove(4);
        assertFalse("Removing 4 from the view should affect the original set", backing.contains(4));
        assertFalse("Removing 4 from the view should affect the safe set", safeSet.contains(4));
    }
}
