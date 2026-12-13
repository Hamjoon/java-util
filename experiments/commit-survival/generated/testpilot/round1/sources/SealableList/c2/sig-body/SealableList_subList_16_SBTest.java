package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@code subList(int, int)} method of {@link SealableList}.
 */
public class SealableList_subList_16_SBTest {

    @Test
    public void testSubList() {
        // Arrange: create a mutable backing list and wrap it in a SealableList
        List<Integer> backing = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            backing.add(i);               // backing = [1,2,3,4,5]
        }
        SealableList<Integer> sealable = new SealableList<>(backing, () -> false);

        // Act: obtain a sub‑list view from index 1 (inclusive) to 4 (exclusive)
        List<Integer> sub = sealable.subList(1, 4); // expected view = [2,3,4]

        // Assert: the returned object is a SealableList and contains the expected elements
        assertTrue("subList should be a SealableList", sub instanceof SealableList);
        assertEquals("subList size", 3, sub.size());
        assertEquals("first element of subList", Integer.valueOf(2), sub.get(0));
        assertEquals("second element of subList", Integer.valueOf(3), sub.get(1));
        assertEquals("third element of subList", Integer.valueOf(4), sub.get(2));

        // Mutate the sub‑list and verify that the change is reflected in the original list
        sub.add(Integer.valueOf(6)); // adds at the end of the sub‑list (index 3)

        // Expected state after addition:
        // original backing list: [1,2,3,4,6,5]
        // sub list view:        [2,3,4,6]
        assertEquals("original list size after subList add", 6, backing.size());
        assertEquals("original list element at index 4 after add", Integer.valueOf(6), backing.get(4));
        assertEquals("subList size after add", 4, sub.size());
        assertEquals("last element of subList after add", Integer.valueOf(6), sub.get(3));

        // Remove an element via the sub‑list and verify propagation
        sub.remove(Integer.valueOf(3)); // removes the element '3' from the view

        // Expected state:
        // original backing list: [1,2,4,6,5]
        // sub list view:        [2,4,6]
        assertEquals("original list size after subList remove", 5, backing.size());
        assertFalse("original list should no longer contain 3", backing.contains(3));
        assertEquals("subList size after remove", 3, sub.size());
        assertEquals("second element of subList after remove", Integer.valueOf(4), sub.get(1));
    }
}
