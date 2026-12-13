package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class DeepEquals_deepEquals_2_STest {

    @Test
    public void testDeepEquals() {
        // Two collections with the same elements but in different order
        List<Integer> listA = Arrays.asList(1, 2, 3);
        List<Integer> listB = Arrays.asList(3, 2, 1);

        // Default behaviour – order matters → should be false
        assertFalse("Lists with different order should not be equal by default",
                DeepEquals.deepEquals(listA, listB, Collections.emptyMap()));

        // With the 'ignoreCollectionOrder' option set to true – order is ignored → should be true
        Map<String, Object> opts = new HashMap<>();
        opts.put("ignoreCollectionOrder", Boolean.TRUE);
        assertTrue("Lists should be equal when collection order is ignored",
                DeepEquals.deepEquals(listA, listB, opts));

        // Verify that the method also works for equal objects without any options
        List<Integer> listC = Arrays.asList(1, 2, 3);
        assertTrue("Identical lists should be equal without options",
                DeepEquals.deepEquals(listA, listC, Collections.emptyMap()));

        // Null handling – both nulls are equal, one null vs non‑null is not
        assertTrue("Both nulls should be equal",
                DeepEquals.deepEquals(null, null, Collections.emptyMap()));
        assertFalse("Null vs non‑null should not be equal",
                DeepEquals.deepEquals(listA, null, Collections.emptyMap()));
    }
}
