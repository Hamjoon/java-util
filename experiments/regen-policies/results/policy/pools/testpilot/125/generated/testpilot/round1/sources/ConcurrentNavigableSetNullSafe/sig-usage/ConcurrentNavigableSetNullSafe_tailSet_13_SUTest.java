package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.util.Arrays;
import java.util.NavigableSet;
import java.util.SortedSet;

import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_tailSet_13_SUTest {

    @Test
    public void testTailSet() {
        // Arrange – create a null‑safe navigable set and populate it
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 3, 5, 7, null));

        // Act – inclusive tailSet starting at 5
        SortedSet<Integer> inclusiveTail = set.tailSet(5, true);
        // Act – exclusive tailSet starting at 5
        SortedSet<Integer> exclusiveTail = set.tailSet(5, false);
        // Act – tailSet starting at null (should return the whole set)
        SortedSet<Integer> nullTail = set.tailSet(null, true);

        // Assert – inclusive tail contains 5, 7 and null (null is considered the greatest element)
        assertEquals("Inclusive tail should have 3 elements", 3, inclusiveTail.size());
        assertTrue("Inclusive tail must contain 5", inclusiveTail.contains(5));
        assertTrue("Inclusive tail must contain 7", inclusiveTail.contains(7));
        assertTrue("Inclusive tail must contain null", inclusiveTail.contains(null));

        // Assert – exclusive tail does NOT contain 5 but contains 7 and null
        assertEquals("Exclusive tail should have 2 elements", 2, exclusiveTail.size());
        assertFalse("Exclusive tail must NOT contain 5", exclusiveTail.contains(5));
        assertTrue("Exclusive tail must contain 7", exclusiveTail.contains(7));
        assertTrue("Exclusive tail must contain null", exclusiveTail.contains(null));

        // Assert – tail starting at null returns the whole set (including null)
        assertEquals("Null‑start tail should have 5 elements", 5, nullTail.size());
        assertTrue("Null‑start tail must contain 1", nullTail.contains(1));
        assertTrue("Null‑start tail must contain 3", nullTail.contains(3));
        assertTrue("Null‑start tail must contain 5", nullTail.contains(5));
        assertTrue("Null‑start tail must contain 7", nullTail.contains(7));
        assertTrue("Null‑start tail must contain null", nullTail.contains(null));

        // Verify that the view is live – removing an element from the tail view removes it from the original set
        inclusiveTail.remove(7);
        assertFalse("Original set must no longer contain 7 after removal via tail view", set.contains(7));
        assertFalse("Inclusive tail view must no longer contain 7 after removal", inclusiveTail.contains(7));
        // The exclusive view should also reflect the removal
        assertFalse("Exclusive tail view must no longer contain 7 after removal", exclusiveTail.contains(7));
    }
}
