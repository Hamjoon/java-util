package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConcurrentList_subList_26_STest {

    @Test
    public void testSubList() {
        // Prepare a list with known contents
        ConcurrentList<Integer> list = new ConcurrentList<>();
        for (int i = 0; i < 10; i++) {
            list.add(i);
        }

        // ----- Normal subList -----
        List<Integer> sub = list.subList(2, 5); // expected [2,3,4]
        assertEquals("Sublist size should be 3", 3, sub.size());
        assertThat("Sublist contents", sub, Matchers.contains(2, 3, 4));

        // ----- Mutate subList and verify it reflects in the original list -----
        sub.set(0, 20);                     // replace 2 with 20
        assertEquals("Original list should reflect set on sublist", Integer.valueOf(20), list.get(2));

        sub.remove(1);                      // remove element 3 (now at index 1 of sublist)
        assertEquals("Original list size should shrink after removal via sublist", 9, list.size());
        // After removal, element that was 4 shifts to index 3 in the original list
        assertEquals("Element after removal should shift correctly", Integer.valueOf(4), list.get(3));

        // ----- Empty subList -----
        List<Integer> empty = list.subList(0, 0);
        assertTrue("Empty sublist should be empty", empty.isEmpty());

        // ----- Boundary checks – expect exceptions -----
        // fromIndex < 0
        try {
            list.subList(-1, 5);
            fail("Expected IndexOutOfBoundsException for negative fromIndex");
        } catch (IndexOutOfBoundsException ignored) { }

        // toIndex > size
        try {
            list.subList(5, 15);
            fail("Expected IndexOutOfBoundsException for toIndex beyond size");
        } catch (IndexOutOfBoundsException ignored) { }

        // fromIndex > toIndex
        try {
            list.subList(5, 3);
            fail("Expected IllegalArgumentException when fromIndex > toIndex");
        } catch (IllegalArgumentException ignored) { }
    }
}
