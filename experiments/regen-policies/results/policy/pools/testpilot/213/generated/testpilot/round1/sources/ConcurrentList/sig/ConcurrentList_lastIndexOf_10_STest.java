package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_lastIndexOf_10_STest {

    @Test
    public void testLastIndexOf() {
        // Create a list with duplicate values and nulls
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add(null);
        list.add("beta");
        list.add("alpha");
        list.add(null);

        // The last occurrence of null should be at index 4
        assertEquals(4, list.lastIndexOf(null));

        // The last occurrence of "alpha" should be at index 3
        assertEquals(3, list.lastIndexOf("alpha"));

        // An element that does not exist should return -1
        assertEquals(-1, list.lastIndexOf("gamma"));
    }
}
