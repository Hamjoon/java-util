package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#headSet(Object, boolean)}.
 */
public class SealableNavigableSet_headSet_23_STest {

    @Test
    public void testHeadSet() {
        // --------------------------------------------------------------------
        // 1. Build a backing TreeSet with known ordering.
        // --------------------------------------------------------------------
        NavigableSet<Integer> backing = new TreeSet<>(Arrays.asList(1, 2, 3, 4, 5));
        // Explicitly specify the generic type argument to avoid inference issues.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(backing);

        // --------------------------------------------------------------------
        // 2. Verify exclusive headSet (toElement = 4, inclusive = false)
        // --------------------------------------------------------------------
        NavigableSet<Integer> exclusiveHead = set.headSet(4, false);
        assertThat("Exclusive headSet should contain 1,2,3", exclusiveHead,
                Matchers.contains(1, 2, 3));

        // --------------------------------------------------------------------
        // 3. Verify inclusive headSet (toElement = 4, inclusive = true)
        // --------------------------------------------------------------------
        NavigableSet<Integer> inclusiveHead = set.headSet(4, true);
        assertThat("Inclusive headSet should contain 1,2,3,4", inclusiveHead,
                Matchers.contains(1, 2, 3, 4));

        // --------------------------------------------------------------------
        // 4. Mutate the exclusive headSet and ensure the change is reflected
        //    in the original SealableNavigableSet.
        // --------------------------------------------------------------------
        exclusiveHead.add(0);               // add element below the range
        exclusiveHead.remove(2);            // remove an existing element

        // The original set must now contain the modifications.
        assertTrue("Original set should contain newly added element 0", set.contains(0));
        assertFalse("Original set should no longer contain removed element 2", set.contains(2));

        // The inclusive headSet should also reflect the same view changes.
        assertThat("Inclusive headSet after mutation should contain 0,1,3,4",
                inclusiveHead, Matchers.contains(0, 1, 3, 4));

        // --------------------------------------------------------------------
        // 5. Verify that the size of the original set matches expectations.
        // --------------------------------------------------------------------
        // Original elements: 0,1,3,4,5 (2 was removed)
        assertEquals("Original set size should be 5 after mutations", 5, set.size());
        assertThat("Original set contents", set,
                Matchers.contains(0, 1, 3, 4, 5));
    }
}
