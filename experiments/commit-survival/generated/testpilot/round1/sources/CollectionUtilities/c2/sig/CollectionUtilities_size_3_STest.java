package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link CollectionUtilities#size(java.util.Collection)}.
 */
public class CollectionUtilities_size_3_STest {

    @Test
    public void testSize() {
        // Null collection should be treated as size 0
        assertEquals("Null collection should have size 0", 0, CollectionUtilities.size(null));

        // Empty collection should return 0
        List<String> empty = Collections.emptyList();
        assertEquals("Empty collection should have size 0", 0, CollectionUtilities.size(empty));

        // Collection with elements should return the correct size
        List<Integer> numbers = new ArrayList<>();
        numbers.add(1);
        numbers.add(2);
        numbers.add(3);
        assertEquals("Collection with three elements should have size 3", 3, CollectionUtilities.size(numbers));

        // Verify that the method does not modify the collection
        List<String> original = new ArrayList<>();
        original.add("a");
        original.add("b");
        int sizeBefore = original.size();
        int reportedSize = CollectionUtilities.size(original);
        assertEquals("Reported size should match actual size", sizeBefore, reportedSize);
        assertEquals("Collection should remain unchanged after size call", sizeBefore, original.size());
    }
}
