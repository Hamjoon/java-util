package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_set_18_SBTest {

    @Test
    public void testSet() {
        // Arrange: create a list with known elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Act: replace the element at index 1
        String previous = list.set(1, "delta");

        // Assert: the returned value is the old element
        assertEquals("beta", previous);
        // The new element is now at the same index
        assertEquals("delta", list.get(1));
        // The size of the list is unchanged
        assertEquals(3, list.size());

        // Additional check: setting at an invalid index should throw IndexOutOfBoundsException
        try {
            list.set(5, "out-of-bounds");
            fail("Expected IndexOutOfBoundsException for index 5");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        // Verify that the list content after the exception attempt is unchanged
        assertEquals("alpha", list.get(0));
        assertEquals("delta", list.get(1));
        assertEquals("gamma", list.get(2));
    }
}
