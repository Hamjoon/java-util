package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link SealableList#add(int, Object)}.
 */
public class SealableList_add_25_SBTest {

    @Test
    public void testAdd() {
        // Create an empty SealableList and populate it using add(int, T)
        SealableList<Integer> list = new SealableList<>();
        list.add(0, 1); // list: [1]
        list.add(1, 3); // list: [1, 3]

        // Insert element at index 1 and verify ordering
        list.add(1, 2); // expected list: [1, 2, 3]
        assertEquals("Size after insertion should be 3", 3, list.size());
        assertEquals(Integer.valueOf(1), list.get(0));
        assertEquals(Integer.valueOf(2), list.get(1));
        assertEquals(Integer.valueOf(3), list.get(2));

        // Seal the list and verify that further modifications throw an exception
        list.seal();

        try {
            list.add(0, 0);
            fail("Expected IllegalStateException when adding to a sealed list");
        } catch (IllegalStateException expected) {
            // Expected path – the list is sealed and cannot be modified.
        }

        // Ensure the list content has not changed after the failed add attempt
        assertEquals(3, list.size());
        assertEquals(Integer.valueOf(1), list.get(0));
        assertEquals(Integer.valueOf(2), list.get(1));
        assertEquals(Integer.valueOf(3), list.get(2));
    }
}
