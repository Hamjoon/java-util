package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

public class CollectionUtilities_setOf_5_SBTest {

    @Test
    public void testSetOf() {
        // 1. null input -> empty unmodifiable set
        Set<String> nullSet = CollectionUtilities.setOf((String[]) null);
        assertTrue("Set should be empty for null input", nullSet.isEmpty());
        try {
            nullSet.add("x");
            fail("Expected UnsupportedOperationException for nullSet.add()");
        } catch (UnsupportedOperationException ignored) { }

        // 2. empty array -> empty unmodifiable set
        Set<Integer> emptySet = CollectionUtilities.setOf(new Integer[0]);
        assertTrue("Set should be empty for empty array", emptySet.isEmpty());
        try {
            emptySet.add(1);
            fail("Expected UnsupportedOperationException for emptySet.add()");
        } catch (UnsupportedOperationException ignored) { }

        // 3. non‑empty array -> unmodifiable set preserving insertion order, duplicates removed
        String[] items = {"alpha", "beta", "gamma", "alpha"};
        Set<String> resultSet = CollectionUtilities.setOf(items);

        // size should reflect unique elements only
        assertEquals("Set should contain 3 unique elements", 3, resultSet.size());

        // order should be the order of first occurrence (LinkedHashSet semantics)
        assertArrayEquals("Set order should preserve insertion order without duplicates",
                new Object[]{"alpha", "beta", "gamma"},
                resultSet.toArray());

        // verify unmodifiable behaviour
        try {
            resultSet.add("delta");
            fail("Expected UnsupportedOperationException for resultSet.add()");
        } catch (UnsupportedOperationException ignored) { }

        // verify that the original array is not affected by changes to the set (defensive copy)
        items[0] = "changed";
        assertEquals("alpha", resultSet.iterator().next());
    }
}
