package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class DeepEquals_deepEquals_2_STest {

    @Test
    public void testDeepEquals() {
        // Prepare two lists containing the same elements but in different order
        List<Map<String, Integer>> listA = new ArrayList<>();
        List<Map<String, Integer>> listB = new ArrayList<>();

        Map<String, Integer> map1 = new HashMap<>();
        map1.put("one", 1);
        map1.put("two", 2);

        Map<String, Integer> map2 = new HashMap<>();
        map2.put("three", 3);
        map2.put("four", 4);

        // listA: [map1, map2]
        listA.add(map1);
        listA.add(map2);

        // listB: [map2, map1]  (order reversed)
        listB.add(map2);
        listB.add(map1);

        // 1) Without any options deepEquals should consider order and therefore return false
        // Use a mutable map for options (DeepEquals may try to modify it internally)
        Map<String, Object> emptyOptions = new HashMap<>();
        boolean withoutOptions = DeepEquals.deepEquals(listA, listB, emptyOptions);
        assertFalse("DeepEquals should be false when collection order differs and no options are set", withoutOptions);

        // 2) With the 'ignoreCollectionOrder' option set to true, deepEquals should ignore order and return true
        Map<String, Object> options = new HashMap<>();
        options.put("ignoreCollectionOrder", Boolean.TRUE);
        boolean withIgnoreOrder = DeepEquals.deepEquals(listA, listB, options);
        assertTrue("DeepEquals should be true when collection order is ignored via options", withIgnoreOrder);

        // 3) Verify that deepEquals also works for identical objects (should be true regardless of options)
        boolean identical = DeepEquals.deepEquals(listA, listA, options);
        assertTrue("DeepEquals should be true for identical objects", identical);
    }
}
