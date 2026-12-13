package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Tests for {@link SealableList#retainAll(Collection)}.
 */
public class SealableList_retainAll_22_STest {

    @Test
    public void testRetainAll() {
        // 1. Normal retainAll – list changes
        SealableList<Integer> list = new SealableList<>(Arrays.asList(1, 2, 3, 2));
        Collection<Integer> toKeep = Arrays.asList(2, 3);
        boolean changed = list.retainAll(toKeep);
        assertTrue("retainAll should report a change when elements are removed", changed);
        // Expected order is preserved, duplicates kept
        assertThat(list, Matchers.contains(2, 3, 2));

        // 2. retainAll where nothing is removed – list unchanged
        SealableList<String> listAll = new SealableList<>(Arrays.asList("a", "b"));
        Collection<String> superset = Arrays.asList("a", "b", "c");
        boolean unchanged = listAll.retainAll(superset);
        assertFalse("retainAll should report no change when all elements are retained", unchanged);
        assertThat(listAll, Matchers.contains("a", "b"));

        // 3. retainAll on a sealed list – should throw IllegalStateException
        SealableList<Integer> sealed = new SealableList<>(Arrays.asList(1, 2, 3));
        sealed.seal(); // make the list immutable
        try {
            sealed.retainAll(Arrays.asList(1, 2));
            fail("Expected IllegalStateException when calling retainAll on a sealed list");
        } catch (IllegalStateException expected) {
            // expected exception
        }
    }
}
