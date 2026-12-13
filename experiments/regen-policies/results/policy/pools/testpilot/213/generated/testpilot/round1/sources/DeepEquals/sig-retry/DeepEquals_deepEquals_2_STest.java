package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class DeepEquals_deepEquals_2_STest {

    @Test
    public void testDeepEquals() {
        // Two lists with the same elements but in different order
        // Use mutable ArrayList instances – DeepEquals' ignoreCollectionOrder works with these
        List<Integer> list1 = new ArrayList<>(Arrays.asList(1, 2, 3));
        List<Integer> list2 = new ArrayList<>(Arrays.asList(3, 2, 1));

        // Without any options DeepEquals should consider the order significant → false
        Map<String, Object> noOptions = new HashMap<>();
        assertFalse("Lists with different order should not be equal without options",
                DeepEquals.deepEquals(list1, list2, noOptions));

        // With the 'ignoreCollectionOrder' option set to true the order is ignored → true
        Map<String, Object> ignoreOrder = new HashMap<>();
        ignoreOrder.put("ignoreCollectionOrder", Boolean.TRUE);
        assertTrue("Lists with different order should be equal when ignoreCollectionOrder is true",
                DeepEquals.deepEquals(list1, list2, ignoreOrder));

        // Verify that deepEquals also works for nested structures using the same option
        Map<String, Object> map1 = new HashMap<>();
        map1.put("numbers", list1);
        Map<String, Object> map2 = new HashMap<>();
        map2.put("numbers", list2);
        assertTrue("Nested structures should respect ignoreCollectionOrder option",
                DeepEquals.deepEquals(map1, map2, ignoreOrder));
    }
}
