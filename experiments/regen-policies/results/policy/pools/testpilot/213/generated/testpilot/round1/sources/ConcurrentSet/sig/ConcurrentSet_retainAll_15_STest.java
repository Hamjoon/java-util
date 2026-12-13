package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Tests for {@link ConcurrentSet#retainAll(Collection)}.
 */
public class ConcurrentSet_retainAll_15_STest {

    @Test
    public void testRetainAll() {
        // Arrange: create a set with three distinct elements.
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(1);
        set.add(2);
        set.add(3);

        // Act 1: retain only a subset (2,3) plus an element not present (4).
        Collection<Integer> retainSubset = Arrays.asList(2, 3, 4);
        boolean changed = set.retainAll(retainSubset);

        // Assert 1: the method reports a change and the set now contains only 2 and 3.
        assertTrue("retainAll should report that the set changed", changed);
        assertEquals("Set should contain exactly two elements after retainAll", 2, set.size());
        assertTrue("Set should contain element 2", set.contains(2));
        assertTrue("Set should contain element 3", set.contains(3));
        assertFalse("Element 1 should have been removed", set.contains(1));

        // Act 2: call retainAll with a collection that matches the current contents.
        List<Integer> retainAllCurrent = Arrays.asList(2, 3);
        boolean changedSecond = set.retainAll(retainAllCurrent);

        // Assert 2: no change is reported and the set remains unchanged.
        assertFalse("retainAll should report no change when all elements are retained", changedSecond);
        assertEquals("Set size should remain unchanged", 2, set.size());
        assertTrue(set.containsAll(retainAllCurrent));
    }
}
