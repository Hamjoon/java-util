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

        // With the 'ignoreCollectionOrder' option the order is ignored → should be true
        Map<String, Object> options = new HashMap<>();
        options.put("ignoreCollectionOrder", true);
        assertTrue(DeepEquals.deepEquals(list1, list2, options));

        // Verify that the option works for nested structures as well
        Map<String, Object> map1 = new HashMap<>();
        map1.put("numbers", list1);
        Map<String, Object> map2 = new HashMap<>();
        map2.put("numbers", list2);
        assertTrue(DeepEquals.deepEquals(map1, map2, options));

        // Ensure that a mismatching value still fails even with the option enabled
        List<Integer> list3 = Arrays.asList(1, 2, 4);
        assertFalse(DeepEquals.deepEquals(list1, list3, options));
    }
}
