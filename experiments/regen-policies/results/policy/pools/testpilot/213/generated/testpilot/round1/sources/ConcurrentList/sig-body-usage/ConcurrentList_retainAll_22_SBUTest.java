package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;

public class ConcurrentList_retainAll_22_SBUTest {

    @Test
    public void testRetainAll() {
        // Arrange: create a list with several elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3, 4));

        // Act: retain only a subset (including an element not present in the list)
        boolean changed = list.retainAll(Arrays.asList(2, 4, 5));

        // Assert: the operation reports a change and the list now contains only the retained elements
        assertTrue("retainAll should report that the list changed", changed);
        assertEquals("List should contain exactly two elements after retainAll", 2, list.size());
        assertThat("List contents should be the retained elements in original order", list,
                Matchers.contains(2, 4));

        // Act again: retain with a collection that exactly matches the current contents
        boolean unchanged = list.retainAll(Arrays.asList(2, 4));

        // Assert: no change reported and the list remains the same
        assertFalse("retainAll should report no change when the collection matches the list", unchanged);
        assertEquals("List size should remain unchanged", 2, list.size());
        assertThat("List contents should remain unchanged", list, Matchers.contains(2, 4));
    }
}
