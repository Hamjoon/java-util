package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_size_3_SDTest {

    @Test
    public void testSize() {
        // Null collection should be treated as empty and return 0
        assertEquals("Null collection should have size 0", 0, CollectionUtilities.size(null));

        // Empty List
        List<String> emptyList = new ArrayList<>();
        assertEquals("Empty list should have size 0", 0, CollectionUtilities.size(emptyList));

        // List with elements
        List<Integer> intList = Arrays.asList(1, 2, 3, 4, 5);
        assertEquals("List with 5 elements should have size 5", 5, CollectionUtilities.size(intList));

        // Empty Set
        Set<Object> emptySet = new HashSet<>();
        assertEquals("Empty set should have size 0", 0, CollectionUtilities.size(emptySet));

        // Set with duplicate values (duplicates are ignored)
        Set<String> set = new HashSet<>(Arrays.asList("a", "b", "a", "c"));
        assertEquals("Set should contain 3 unique elements", 3, CollectionUtilities.size(set));

        // Collection that is a custom implementation (e.g., LinkedList)
        Collection<Double> linked = new LinkedList<>(Arrays.asList(1.1, 2.2));
        assertEquals("LinkedList with 2 elements should have size 2", 2, CollectionUtilities.size(linked));
    }
}
