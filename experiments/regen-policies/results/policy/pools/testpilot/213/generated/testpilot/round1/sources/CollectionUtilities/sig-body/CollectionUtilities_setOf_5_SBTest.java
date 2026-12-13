package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import java.util.*;

public class CollectionUtilities_setOf_5_SBTest {

    @Test
    public void testSetOf() {
        // 1. null argument -> empty unmodifiable set
        Set<String> nullSet = CollectionUtilities.setOf((String[]) null);
        assertTrue("Set should be empty for null input", nullSet.isEmpty());
        try {
            nullSet.add("x");
            fail("Expected UnsupportedOperationException when adding to null-set");
        } catch (UnsupportedOperationException ignored) {}

        // 2. empty array -> empty unmodifiable set
        Set<Integer> emptySet = CollectionUtilities.setOf(new Integer[0]);
        assertTrue("Set should be empty for empty array", emptySet.isEmpty());
        try {
            emptySet.add(1);
            fail("Expected UnsupportedOperationException when adding to empty-set");
        } catch (UnsupportedOperationException ignored) {}

        // 3. non‑empty array -> unmodifiable set preserving insertion order, no duplicates
        String[] items = {"alpha", "beta", "alpha", "gamma"};
        Set<String> resultSet = CollectionUtilities.setOf(items);

        // Verify contents (duplicates removed)
        assertThat(resultSet, contains("alpha", "beta", "gamma"));
        assertEquals("Set size should reflect unique elements", 3, resultSet.size());

        // Verify order is the same as first occurrence in the array (LinkedHashSet semantics)
        Iterator<String> it = resultSet.iterator();
        assertEquals("alpha", it.next());
        assertEquals("beta", it.next());
        assertEquals("gamma", it.next());

        // Verify immutability
        try {
            resultSet.add("delta");
            fail("Expected UnsupportedOperationException when adding to result set");
        } catch (UnsupportedOperationException ignored) {}

        // Verify that the returned set is indeed unmodifiable via Collections.unmodifiableSet contract
        assertTrue("Result set should be unmodifiable", Collections.unmodifiableSet(resultSet) == resultSet);
    }
}
