package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // Empty lists should have identical hash codes
        ConcurrentList<Integer> empty1 = new ConcurrentList<>();
        ConcurrentList<Integer> empty2 = new ConcurrentList<>();
        assertEquals(empty1.hashCode(), empty2.hashCode());

        // Two lists with the same elements should be equal and have the same hash code
        ConcurrentList<Integer> list1 = new ConcurrentList<>();
        list1.add(1);
        list1.add(2);
        list1.add(3);

        ConcurrentList<Integer> list2 = new ConcurrentList<>();
        list2.add(1);
        list2.add(2);
        list2.add(3);

        assertEquals(list1, list2);
        assertEquals(list1.hashCode(), list2.hashCode());

        // Changing one list should change its hash code
        list2.add(4);
        assertNotEquals(list1.hashCode(), list2.hashCode());
    }
}
