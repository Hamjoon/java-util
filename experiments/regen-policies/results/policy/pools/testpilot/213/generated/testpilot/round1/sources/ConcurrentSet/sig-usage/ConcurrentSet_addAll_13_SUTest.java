package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConcurrentSet_addAll_13_SUTest {

    @Test
    public void testAddAll() {
        // -----------------------------------------------------------------
        // 1. Basic addition – the method should return true when the set
        //    changes and the new elements must be present afterwards.
        // -----------------------------------------------------------------
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("one");                                   // pre‑populate with a single element

        List<String> toAdd = Arrays.asList("one", "two", null);
        boolean changed = set.addAll(toAdd);

        // The set changed because "two" and null were not present before.
        assertTrue("addAll should report a change when new elements are added", changed);
        // The set must now contain exactly the three distinct elements.
        assertThat(set, containsInAnyOrder("one", "two", null));
        assertEquals("Set size must be 3 after addition", 3, set.size());

        // -----------------------------------------------------------------
        // 2. Adding a collection that does not introduce any new elements.
        //    The method must return false and the set must stay unchanged.
        // -----------------------------------------------------------------
        List<String> duplicateAdd = Arrays.asList("two", null, "one");
        boolean unchanged = set.addAll(duplicateAdd);

        assertFalse("addAll should report no change when all elements already exist", unchanged);
        // The content and size must remain exactly the same.
        assertThat(set, containsInAnyOrder("one", "two", null));
        assertEquals("Set size must remain 3 when adding only duplicates", 3, set.size());

        // -----------------------------------------------------------------
        // 3. Adding an empty collection – should also return false and leave the set untouched.
        // -----------------------------------------------------------------
        boolean emptyAdd = set.addAll(Collections.emptyList());

        assertFalse("addAll should report no change when adding an empty collection", emptyAdd);
        assertThat(set, containsInAnyOrder("one", "two", null));
        assertEquals("Set size must remain 3 after adding empty collection", 3, set.size());
    }
}
