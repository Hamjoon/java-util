package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

public class ConcurrentList_add_17_SBTest {

    @Test
    public void testAdd() {
        // Create a fresh ConcurrentList and populate it with three elements.
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(0, 1);
        list.add(1, 2);
        list.add(2, 3);
        assertEquals("Initial size should be 3", 3, list.size());
        assertEquals("Initial order incorrect", List.of(1, 2, 3), list);

        // Insert an element in the middle (index 1). Expected order: 1,99,2,3
        list.add(1, 99);
        assertEquals("Size after middle insert should be 4", 4, list.size());
        assertEquals("Order after middle insert incorrect", List.of(1, 99, 2, 3), list);

        // Append an element using index == size. Expected order: 1,99,2,3,100
        list.add(list.size(), 100);
        assertEquals("Size after append should be 5", 5, list.size());
        assertEquals("Order after append incorrect", List.of(1, 99, 2, 3, 100), list);

        // Verify that adding at a negative index throws IndexOutOfBoundsException
        try {
            list.add(-1, 0);
            fail("Adding at a negative index should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        // Verify that adding beyond the current size throws IndexOutOfBoundsException
        try {
            list.add(list.size() + 1, 0);
            fail("Adding beyond the list size should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }
    }
}
