package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class DeepEquals_deepEquals_2_SBTest {

    @Test
    public void testDeepEquals() {
        /* -----------------------------------------------------------------
         * 1. Verify that collections are considered equal when the
         *    "ignoreCollectionOrder" option is enabled.
         *
         *    DeepEquals treats *any* Collection as unordered when this flag
         *    is true, therefore we can use a List for the test – the library
         *    will internally compare the elements irrespective of their order.
         * ----------------------------------------------------------------- */
        List<Integer> listA = Arrays.asList(1, 2, 3);
        List<Integer> listB = Arrays.asList(3, 2, 1);

        Map<String, Object> options = new HashMap<>();
        options.put("ignoreCollectionOrder", Boolean.TRUE);

        assertTrue("Lists should be equal when order is ignored",
                DeepEquals.deepEquals(listA, listB, options));

        /* -----------------------------------------------------------------
         * 2. When the option is turned off, order matters and the same lists
         *    must be reported as different.
         * ----------------------------------------------------------------- */
        options.put("ignoreCollectionOrder", Boolean.FALSE);
        assertFalse("Lists should NOT be equal when order is considered",
                DeepEquals.deepEquals(listA, listB, options));

        /* -----------------------------------------------------------------
         * 3. Nested structures – a Map that contains a List.
         *
         *    With order ignored the inner lists may appear in any order and
         *    the maps are still equal.
         * ----------------------------------------------------------------- */
        Map<String, Object> mapA = new HashMap<>();
        mapA.put("numbers", listA);
        mapA.put("flag", true);

        Map<String, Object> mapB = new HashMap<>();
        mapB.put("numbers", listA); // same order as listA
        mapB.put("flag", true);

        options.put("ignoreCollectionOrder", Boolean.TRUE);
        assertTrue("Nested maps should be equal (order ignored)",
                DeepEquals.deepEquals(mapA, mapB, options));

        // Change the inner list order in mapB – still equal because order is ignored
        mapB.put("numbers", listB);
        assertTrue("Nested maps should still be equal when inner list order is ignored",
                DeepEquals.deepEquals(mapA, mapB, options));

        /* -----------------------------------------------------------------
         * 4. Disable order‑ignoring – now the inner lists differ, so the maps
         *    must be reported as unequal.
         * ----------------------------------------------------------------- */
        options.put("ignoreCollectionOrder", Boolean.FALSE);
        assertFalse("Nested maps should NOT be equal when inner list order is considered",
                DeepEquals.deepEquals(mapA, mapB, options));
    }
}
