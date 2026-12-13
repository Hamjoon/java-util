package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class ConcurrentSet_removeAll_14_STest {

    @Test
    public void testRemoveAll() {
        // Setup a ConcurrentSet with known elements
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList(1, 2, 3, 4));

        // 1) Remove a collection that partially overlaps the set
        Collection<Integer> toRemove = Arrays.asList(2, 3, 5);
        boolean changed = set.removeAll(toRemove);
        assertTrue("removeAll should report a change when elements are removed", changed);
        assertThat("Set should contain only the non‑removed elements", set, containsInAnyOrder(1, 4));

        // 2) Remove a collection that does NOT overlap the set
        Collection<Integer> noOverlap = Arrays.asList(6, 7);
        boolean changedNoOverlap = set.removeAll(noOverlap);
        assertFalse("removeAll should report no change when nothing is removed", changedNoOverlap);
        assertThat("Set should remain unchanged after a no‑op removal", set, containsInAnyOrder(1, 4));

        // 3) Remove an empty collection
        boolean changedEmpty = set.removeAll(Collections.emptyList());
        assertFalse("removeAll should report no change when given an empty collection", changedEmpty);
        assertThat("Set should remain unchanged after removing an empty collection", set, containsInAnyOrder(1, 4));

        // 4) Verify that a null argument results in NPE
        try {
            set.removeAll(null);
            fail("removeAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
