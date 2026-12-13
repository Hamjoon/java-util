package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link CollectionUtilities#size(Collection)}.
 */
public class CollectionUtilities_size_3_SUTest {

    @Test
    public void testSize() {
        // null collection should be treated as size 0
        assertEquals("size(null) should be 0", 0, CollectionUtilities.size(null));

        // empty collection
        List<String> empty = Collections.emptyList();
        assertEquals("size(empty list) should be 0", 0, CollectionUtilities.size(empty));

        // collection with a few elements
        List<Integer> numbers = new ArrayList<>();
        numbers.add(10);
        numbers.add(20);
        numbers.add(30);
        assertEquals("size(list with 3 elements) should be 3", 3, CollectionUtilities.size(numbers));

        // collection after removal of elements
        numbers.remove(Integer.valueOf(20));
        assertEquals("size(list after removing one element) should be 2", 2, CollectionUtilities.size(numbers));

        // collection that is a view (unmodifiable)
        List<Integer> unmodifiable = Collections.unmodifiableList(numbers);
        assertEquals("size(unmodifiable view) should reflect underlying size", 2, CollectionUtilities.size(unmodifiable));
    }
}
