package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_add_14_STest {

    @Test
    public void testAdd() {
        // Create an empty ConcurrentList
        ConcurrentList<String> list = new ConcurrentList<>();

        // Add first element and verify the result
        boolean addedFirst = list.add("hello");
        assertTrue("add should return true for a successful insertion", addedFirst);
        assertEquals("List size should be 1 after adding one element", 1, list.size());
        assertEquals("First element should be 'hello'", "hello", list.get(0));

        // Add second element and verify the result
        boolean addedSecond = list.add("world");
        assertTrue("add should return true for a successful insertion", addedSecond);
        assertEquals("List size should be 2 after adding two elements", 2, list.size());
        assertEquals("Second element should be 'world'", "world", list.get(1));
    }
}
