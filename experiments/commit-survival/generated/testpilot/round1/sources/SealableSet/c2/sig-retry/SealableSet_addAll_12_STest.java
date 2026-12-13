package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import com.cedarsoftware.util.SealableHashSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SealableSet#addAll(java.util.Collection)}.
 */
public class SealableSet_addAll_12_STest {

    @Test
    public void testAddAll() {
        // Create a fresh SealableSet and add a single element.
        SealableSet<Integer> set = new SealableHashSet<>();
        assertTrue("Initial add should succeed", set.add(1));

        // Prepare a collection that contains new elements and a duplicate.
        List<Integer> firstBatch = Arrays.asList(2, 3, 1);
        boolean changed = set.addAll(firstBatch);

        // The set should report a change, contain three distinct elements,
        // and have the expected size.
        assertTrue("addAll should return true when new elements are added", changed);
        assertEquals("Set size after first addAll", 3, set.size());
        assertThat("Set contents after first addAll", set, Matchers.containsInAnyOrder(1, 2, 3));

        // Adding a collection that only contains already‑present elements must not modify the set.
        List<Integer> duplicateBatch = Arrays.asList(1, 2);
        boolean changedAgain = set.addAll(duplicateBatch);
        assertFalse("addAll should return false when no new elements are added", changedAgain);
        assertEquals("Set size should remain unchanged after adding only duplicates", 3, set.size());

        // Seal the set and verify that further modifications are prohibited.
        set.seal();
        try {
            set.addAll(Collections.singleton(4));
            fail("Expected IllegalStateException when calling addAll on a sealed set");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes.
        }
    }
}
