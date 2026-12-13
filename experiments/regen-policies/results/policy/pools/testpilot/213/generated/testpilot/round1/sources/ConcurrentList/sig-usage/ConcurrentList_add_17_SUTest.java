package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConcurrentList_add_17_SUTest {

    @Test
    public void testAdd() {
        // Create a list with a few initial elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Insert at the beginning
        list.add(0, "start");
        assertEquals(4, list.size());
        assertEquals("start", list.get(0));
        assertEquals("a", list.get(1));

        // Insert in the middle
        list.add(2, "mid");
        // Expected order: start, a, mid, b, c
        assertEquals(5, list.size());
        assertEquals("mid", list.get(2));

        // Insert at the end (index == size)
        list.add(list.size(), "end");
        assertEquals(6, list.size());
        assertEquals("end", list.get(5));

        // Verify the whole ordering
        assertThat(list, Matchers.contains("start", "a", "mid", "b", "c", "end"));

        // Out‑of‑bounds: negative index
        try {
            list.add(-1, "neg");
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // Out‑of‑bounds: index greater than size
        try {
            list.add(list.size() + 1, "too far");
            fail("Expected IndexOutOfBoundsException for index > size");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // Insert a null element and ensure shifting works
        list.add(3, null);
        assertEquals(7, list.size());
        assertNull(list.get(3));
        // Elements after the insertion point should have shifted right
        assertEquals("b", list.get(4));
    }
}
