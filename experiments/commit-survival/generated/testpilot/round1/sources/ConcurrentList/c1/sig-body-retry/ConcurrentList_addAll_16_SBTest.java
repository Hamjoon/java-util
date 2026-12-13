package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ConcurrentList#addAll(int, java.util.Collection)}.
 */
public class ConcurrentList_addAll_16_SBTest {

    @Test
    public void testAddAll() {
        // --------------------------------------------------------------------
        // 1. Normal insertion in the middle of the list
        // --------------------------------------------------------------------
        // Use a mutable backing list (ArrayList) because Arrays.asList returns a
        // fixed‑size list that does not support addAll.
        ConcurrentList<String> list = new ConcurrentList<>(
                new ArrayList<>(Arrays.asList("A", "B", "C"))
        );
        List<String> toInsert = Arrays.asList("X", "Y");
        boolean changed = list.addAll(1, toInsert); // expect A X Y B C

        assertTrue("addAll should report a change when collection is non‑empty", changed);
        assertThat(list, Matchers.contains("A", "X", "Y", "B", "C"));

        // --------------------------------------------------------------------
        // 2. Insertion of an empty collection – should return false and leave list unchanged
        // --------------------------------------------------------------------
        List<String> empty = Collections.emptyList();
        boolean unchanged = list.addAll(2, empty);
        assertFalse("addAll should return false when the supplied collection is empty", unchanged);
        // list should still be A X Y B C
        assertThat(list, Matchers.contains("A", "X", "Y", "B", "C"));

        // --------------------------------------------------------------------
        // 3. Append at the end (index == size)
        // --------------------------------------------------------------------
        List<String> tail = Arrays.asList("Z1", "Z2");
        boolean appended = list.addAll(list.size(), tail);
        assertTrue(appended);
        assertThat(list, Matchers.contains("A", "X", "Y", "B", "C", "Z1", "Z2"));

        // --------------------------------------------------------------------
        // 4. Insert at the beginning (index == 0)
        // --------------------------------------------------------------------
        List<String> head = Arrays.asList("H1", "H2");
        boolean prepended = list.addAll(0, head);
        assertTrue(prepended);
        assertThat(list, Matchers.contains("H1", "H2", "A", "X", "Y", "B", "C", "Z1", "Z2"));

        // --------------------------------------------------------------------
        // 5. Invalid index – should throw IndexOutOfBoundsException
        // --------------------------------------------------------------------
        try {
            list.addAll(-1, Arrays.asList("bad"));
            fail("addAll should throw IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        try {
            list.addAll(list.size() + 1, Arrays.asList("bad"));
            fail("addAll should throw IndexOutOfBoundsException for index greater than size");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }
    }
}
