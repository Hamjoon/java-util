package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Tests for {@link CollectionUtilities#size(java.util.Collection)}.
 */
public class CollectionUtilities_size_3_SBTest {

    @Test
    public void testSize() {
        // Null collection should be reported as size 0
        assertEquals("Null collection should return 0", 0, CollectionUtilities.size(null));

        // Empty List
        List<String> emptyList = new ArrayList<>();
        assertEquals("Empty list should return 0", 0, CollectionUtilities.size(emptyList));

        // List with elements
        List<String> list = new ArrayList<>(Arrays.asList("a", "b", "c"));
        assertEquals("List with three elements should return 3", 3, CollectionUtilities.size(list));

        // Set with elements
        Set<Integer> set = new HashSet<>(Arrays.asList(1, 2, 3, 4));
        assertEquals("Set with four elements should return 4", 4, CollectionUtilities.size(set));

        // Verify that the method does not modify the collection
        int originalSize = list.size();
        CollectionUtilities.size(list);
        assertEquals("size() must not alter the collection", originalSize, list.size());
    }
}
