package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_lastIndexOf_10_SBTest {

    @Test
    public void testLastIndexOf() {
        // Basic functionality with duplicate elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("a");
        list.add("c");
        list.add("a");

        assertEquals("Last index of 'a' should be 4", 4, list.lastIndexOf("a"));
        assertEquals("Last index of 'b' should be 1", 1, list.lastIndexOf("b"));
        assertEquals("Last index of 'c' should be 3", 3, list.lastIndexOf("c"));
        assertEquals("Element not present should return -1", -1, list.lastIndexOf("d"));

        // Null handling – List.lastIndexOf should support null values
        ConcurrentList<String> nullList = new ConcurrentList<>();
        nullList.add("x");
        nullList.add(null);
        nullList.add("y");
        nullList.add(null);

        assertEquals("Last index of null should be 3", 3, nullList.lastIndexOf(null));

        // Remove nulls and verify -1 is returned
        nullList.remove(3); // remove the last null
        nullList.remove(1); // remove the remaining null
        assertEquals("After removing nulls, lastIndexOf(null) should be -1", -1, nullList.lastIndexOf(null));
    }
}
