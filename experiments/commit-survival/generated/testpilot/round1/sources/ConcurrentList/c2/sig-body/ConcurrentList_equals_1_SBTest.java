package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

public class ConcurrentList_equals_1_SBTest {

    @Test
    public void testEquals() {
        // Create a ConcurrentList with some elements
        ConcurrentList<String> list1 = new ConcurrentList<>();
        list1.add("a");
        list1.add("b");

        // 1. Same reference should be equal
        assertTrue(list1.equals(list1));

        // 2. Another ConcurrentList with identical contents should be equal
        ConcurrentList<String> list2 = new ConcurrentList<>();
        list2.add("a");
        list2.add("b");
        assertTrue(list1.equals(list2));
        assertTrue(list2.equals(list1));

        // 3. A regular List with the same contents should be equal (delegates to internal list.equals)
        List<String> arrayList = new ArrayList<>();
        arrayList.add("a");
        arrayList.add("b");
        assertTrue(list1.equals(arrayList));
        // The reverse direction also holds because both implement List
        assertTrue(arrayList.equals(list1));

        // 4. Different contents should not be equal
        ConcurrentList<String> list3 = new ConcurrentList<>();
        list3.add("a");
        list3.add("c");
        assertFalse(list1.equals(list3));

        // 5. Comparing with null should return false
        assertFalse(list1.equals(null));

        // 6. Comparing with an object of a different type should return false
        assertFalse(list1.equals("not a list"));
    }
}
