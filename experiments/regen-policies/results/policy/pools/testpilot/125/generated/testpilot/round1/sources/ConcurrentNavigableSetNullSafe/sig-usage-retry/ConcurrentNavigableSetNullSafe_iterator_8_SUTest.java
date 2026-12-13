package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentNavigableSetNullSafe_iterator_8_SUTest {

    @Test
    public void testIterator() {
        // Arrange – create a set and populate it with out‑of‑order elements
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("c");
        set.add("a");
        set.add("b");

        // Act – obtain an iterator and walk through the elements
        Iterator<String> iterator = set.iterator();
        List<String> actual = new ArrayList<>();
        while (iterator.hasNext()) {
            actual.add(iterator.next());
        }

        // Assert – the iterator must return the elements in natural (sorted) order
        List<String> expected = Arrays.asList("a", "b", "c");
        assertEquals("Iterator should return elements in sorted order", expected, actual);

        // Additional contract check – the iterator supports remove()
        iterator = set.iterator();
        assertTrue("Iterator should have at least one element", iterator.hasNext());
        String first = iterator.next(); // advance once
        iterator.remove();               // should remove the element without throwing

        // Verify that the element was indeed removed from the set
        assertFalse("Element returned by iterator should be removed from the set", set.contains(first));
        assertEquals("Set size should be reduced by one after iterator.remove()", 2, set.size());

        // Verify the remaining elements are still in natural order
        List<String> remaining = new ArrayList<>();
        for (String s : set) {
            remaining.add(s);
        }
        List<String> expectedRemaining = new ArrayList<>(expected);
        expectedRemaining.remove(first);
        assertEquals("Remaining elements should be in sorted order", expectedRemaining, remaining);
    }
}
