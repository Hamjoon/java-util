package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SealableList#containsAll(java.util.Collection)}.
 */
public class SealableList_containsAll_7_STest {

    @Test
    public void testContainsAll() {
        // SealableList in this version is not generic, so use the raw type
        SealableList list = new SealableList();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // 1. A collection that is fully contained should return true
        List<String> subset = Arrays.asList("alpha", "beta");
        assertTrue("List should contain all elements of subset", list.containsAll(subset));

        // 2. A collection that contains an element not present should return false
        List<String> superset = Arrays.asList("alpha", "delta");
        assertFalse("List should not contain element 'delta'", list.containsAll(superset));

        // 3. An empty collection is always considered contained
        assertTrue("Empty collection should always be contained", list.containsAll(Collections.emptyList()));

        // 4. Collections with null elements behave like a normal List
        List<String> withNull = Arrays.asList("alpha", null);
        assertFalse("List does not contain null, should return false", list.containsAll(withNull));

        // 5. After adding null, containsAll should recognise it
        list.add(null);
        assertTrue("List now contains null, should return true", list.containsAll(withNull));

        // 6. Verify that sealing the list does not affect containsAll semantics
        // The SealableList implements the Sealable interface; use a safe cast.
        if (list instanceof com.cedarsoftware.util.Sealable) {
            ((com.cedarsoftware.util.Sealable) list).seal();
        }

        assertTrue("Sealed list should still contain all elements of subset", list.containsAll(subset));
        assertFalse("Sealed list should still not contain element 'delta'", list.containsAll(superset));
    }
}
