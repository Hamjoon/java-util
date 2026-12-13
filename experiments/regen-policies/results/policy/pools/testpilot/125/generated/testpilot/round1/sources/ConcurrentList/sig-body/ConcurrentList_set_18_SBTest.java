package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConcurrentList_set_18_SBTest {

    @Test
    public void testSet() {
        // Create a ConcurrentList and populate it
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(20);
        list.add(30);

        // Verify initial state
        assertEquals(3, list.size());
        assertEquals(Integer.valueOf(10), list.get(0));
        assertEquals(Integer.valueOf(20), list.get(1));
        assertEquals(Integer.valueOf(30), list.get(2));

        // Replace element at index 1 and capture the returned old value
        Integer oldValue = list.set(1, 99);
        // The old value should be the element that was previously at index 1
        assertEquals(Integer.valueOf(20), oldValue);
        // The new value should be present at the same index
        assertEquals(Integer.valueOf(99), list.get(1));

        // Ensure other elements remain unchanged
        assertEquals(Integer.valueOf(10), list.get(0));
        assertEquals(Integer.valueOf(30), list.get(2));

        // Test that setting at an out‑of‑bounds index throws the correct exception
        try {
            list.set(5, 100);
            fail("Expected IndexOutOfBoundsException for index 5");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Test setting at the last valid index
        Integer previousLast = list.set(list.size() - 1, 77);
        assertEquals(Integer.valueOf(30), previousLast);
        assertEquals(Integer.valueOf(77), list.get(list.size() - 1));

        // Final size should remain unchanged
        assertThat(list.size(), Matchers.is(3));
    }
}
