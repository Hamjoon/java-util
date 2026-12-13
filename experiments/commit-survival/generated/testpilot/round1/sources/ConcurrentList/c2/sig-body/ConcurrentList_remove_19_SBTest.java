package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConcurrentList_remove_19_SBTest {

    @Test
    public void testRemove() {
        // Arrange: create a ConcurrentList and populate it
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Act: remove the element at index 1
        String removed = list.remove(1);

        // Assert: the removed element is correct
        assertEquals("beta", removed);

        // Assert: the list now has the expected size
        assertEquals(2, list.size());

        // Assert: the remaining elements are in the correct order
        assertEquals("alpha", list.get(0));
        assertEquals("gamma", list.get(1));

        // Additional check: removing with an invalid index should throw IndexOutOfBoundsException
        try {
            list.remove(5);
            fail("Expected IndexOutOfBoundsException for index 5");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        try {
            list.remove(-1);
            fail("Expected IndexOutOfBoundsException for index -1");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
