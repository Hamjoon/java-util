package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class DeepEquals_deepEquals_2_SBTest {

    @Test
    public void testDeepEquals() {
        // Prepare two collections with the same elements in different order
        List<Integer> listA = Arrays.asList(1, 2, 3);
        List<Integer> listB = Arrays.asList(3, 2, 1);

        // Options map – first enable collection‑order ignoring
        Map<String, Object> options = new HashMap<>();
        options.put("ignoreCollectionOrder", Boolean.TRUE);

        // With order ignored the two lists should be considered equal
        assertTrue("Lists should be equal when order is ignored",
                DeepEquals.deepEquals(listA, listB, options));

        // Switch the option off – now order matters
        options.put("ignoreCollectionOrder", Boolean.FALSE);
        assertFalse("Lists should NOT be equal when order is considered",
                DeepEquals.deepEquals(listA, listB, options));

        // Verify deep equality on a nested structure (Map containing a List)
        Map<String, Object> mapA = new HashMap<>();
        mapA.put("numbers", listA);
        mapA.put("flag", true);

        Map<String, Object> mapB = new HashMap<>();
        mapB.put("numbers", listA); // same order as listA
        mapB.put("flag", true);

        // With order ignored (or not) the nested maps are equal because the inner lists are identical
        options.put("ignoreCollectionOrder", Boolean.TRUE);
        assertTrue("Nested maps should be equal (order ignored)",
                DeepEquals.deepEquals(mapA, mapB, options));

        // Change the inner list order in mapB and verify the option still works
        mapB.put("numbers", listB);
        assertTrue("Nested maps should still be equal when inner list order is ignored",
                DeepEquals.deepEquals(mapA, mapB, options));

        // Disable order ignoring – now the nested maps differ
        options.put("ignoreCollectionOrder", Boolean.FALSE);
        assertFalse("Nested maps should NOT be equal when inner list order is considered",
                DeepEquals.deepEquals(mapA, mapB, options));
    }
}
