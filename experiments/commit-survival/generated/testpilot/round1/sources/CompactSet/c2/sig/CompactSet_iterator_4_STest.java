package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the iterator() implementation of {@link CompactSet}.
 */
public class CompactSet_iterator_4_STest {

    @Test
    public void testIterator() {
        // Arrange: create a CompactSet with a few distinct elements
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Act: obtain an iterator and walk through the elements
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            String element = it.next();
            iterated.add(element);
            // Remove one specific element via the iterator to test the remove() support
            if ("beta".equals(element)) {
                it.remove();
            }
        }

        // Assert: the iterator returned all elements that were present before removal
        assertThat("Iterator should have visited all three elements",
                iterated, containsInAnyOrder("alpha", "beta", "gamma"));

        // The element removed via iterator must no longer be in the set
        assertFalse("Set should no longer contain the removed element", set.contains("beta"));
        // The size must reflect the removal
        assertEquals("Set size should be reduced by one after iterator.remove()", 2, set.size());

        // The remaining elements must still be present
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("gamma"));
    }
}
