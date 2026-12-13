package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_get_8_SBUTest {

    @Test
    public void testGet() {
        // Arrange: create a list and populate it
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Act & Assert: verify that get returns the expected elements
        assertEquals("alpha", list.get(0));
        assertEquals("beta",  list.get(1));
        assertEquals("gamma", list.get(2));

        // Act & Assert: verify that an out‑of‑bounds index throws the correct exception
        try {
            list.get(3);
            fail("Expected IndexOutOfBoundsException for index 3");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception – test passes
        }

        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception – test passes
        }
    }
}
