package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Tests the {@link CompactSet#iterator()} implementation.
 */
public class CompactSet_iterator_11_SBTest {

    @Test
    public void testIterator() {
        // Arrange – create a set with a few distinct elements
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Act – obtain an iterator and walk through the elements
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // Assert – the iterator must have visited every element exactly once
        assertThat(iterated, Matchers.containsInAnyOrder("alpha", "beta", "gamma"));
        assertEquals("Set size should remain unchanged after iteration", 3, set.size());

        // Act – test the iterator's remove capability
        Iterator<String> removeIt = set.iterator();
        assertTrue(removeIt.hasNext());
        String first = removeIt.next(); // remove the first element we encounter
        removeIt.remove();

        // Assert – the element must be gone and the set size reduced
        assertFalse("Removed element should no longer be present", set.contains(first));
        assertEquals("Set size should be decremented after removal via iterator", 2, set.size());

        // Additional sanity check – the remaining elements are the ones we didn't remove
        List<String> remaining = new ArrayList<>();
        for (String s : set) {
            remaining.add(s);
        }
        assertThat(remaining, Matchers.containsInAnyOrder(
                // the two elements that were not removed
                set.contains("alpha") ? "alpha" : set.contains("beta") ? "beta" : "gamma",
                set.contains("alpha") && !first.equals("alpha") ? "alpha"
                        : set.contains("beta") && !first.equals("beta") ? "beta"
                        : "gamma"));
    }
}
