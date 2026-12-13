package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class DeepEquals_deepEquals_2_STest {

    @Test
    public void testDeepEquals() {
        // Two lists with the same elements but in different order
        List<Integer> list1 = Arrays.asList(1, 2, 3);
        List<Integer> list2 = Arrays.asList(3, 2, 1);

        // Without any options the order matters → should be false
        assertFalse(DeepEquals.deepEquals(list1, list2, Collections.emptyMap()));

        // The 'ignoreCollectionOrder' option does NOT affect List ordering,
        // it only applies to unordered collections such as Set.
        // Therefore the result should still be false.
        Map<String, Object> options = new HashMap<>();
        options.put("ignoreCollectionOrder", true);
        assertFalse(DeepEquals.deepEquals(list1, list2, options));

        // Use Sets where order is irrelevant; the option should make them equal.
        Set<Integer> set1 = new HashSet<>(Arrays.asList(1, 2, 3));
        Set<Integer> set2 = new HashSet<>(Arrays.asList(3, 2, 1));
        assertTrue(DeepEquals.deepEquals(set1, set2, options));

        // Verify that the option works for nested structures as well (Map containing Sets)
        Map<String, Object> map1 = new HashMap<>();
        map1.put("numbers", set1);
        Map<String, Object> map2 = new HashMap<>();
        map2.put("numbers", set2);
        assertTrue(DeepEquals.deepEquals(map1, map2, options));

        // Ensure that a mismatching value still fails even with the option enabled
        Set<Integer> set3 = new HashSet<>(Arrays.asList(1, 2, 4));
        assertFalse(DeepEquals.deepEquals(set1, set3, options));
    }
}
