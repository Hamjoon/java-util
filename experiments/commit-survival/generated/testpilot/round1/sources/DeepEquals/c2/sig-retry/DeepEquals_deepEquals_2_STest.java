package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class DeepEquals_deepEquals_2_STest {

    @Test
    public void testDeepEquals() {
        // Two collections with the same elements but in different order
        // Use LinkedHashSet to preserve insertion order so that the default
        // comparison (order‑sensitive) will treat them as different.
        Set<Integer> setA = new LinkedHashSet<>(Arrays.asList(1, 2, 3));
        Set<Integer> setB = new LinkedHashSet<>(Arrays.asList(3, 2, 1));

        // Default behaviour – order matters → should be false
        assertFalse("Sets with different insertion order should not be equal by default",
                DeepEquals.deepEquals(setA, setB, Collections.emptyMap()));

        // With the 'ignoreCollectionOrder' option set to true – order is ignored → should be true
        Map<String, Object> opts = new HashMap<>();
        opts.put("ignoreCollectionOrder", Boolean.TRUE);
        assertTrue("Sets should be equal when collection order is ignored",
                DeepEquals.deepEquals(setA, setB, opts));

        // Verify that the method also works for equal objects without any options
        Set<Integer> setC = new LinkedHashSet<>(Arrays.asList(1, 2, 3));
        assertTrue("Identical sets should be equal without options",
                DeepEquals.deepEquals(setA, setC, Collections.emptyMap()));

        // Null handling – both nulls are equal, one null vs non‑null is not
        assertTrue("Both nulls should be equal",
                DeepEquals.deepEquals(null, null, Collections.emptyMap()));
        assertFalse("Null vs non‑null should not be equal",
                DeepEquals.deepEquals(setA, null, Collections.emptyMap()));
    }
}
