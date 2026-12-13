package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_get_8_SBTest {

    @Test
    public void testGet() {
        // Arrange: create a ConcurrentList and populate it
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("first");
        list.add("second");
        list.add("third");

        // Act & Assert: verify that get returns the correct elements
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));
        assertEquals("third", list.get(2));

        // Assert: requesting an out‑of‑bounds index should throw IndexOutOfBoundsException
        try {
            list.get(3);
            fail("Expected IndexOutOfBoundsException for index 3");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
