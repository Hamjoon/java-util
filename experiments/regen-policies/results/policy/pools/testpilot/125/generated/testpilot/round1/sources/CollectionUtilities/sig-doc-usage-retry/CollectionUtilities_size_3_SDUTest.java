package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link CollectionUtilities#size(Collection)}.
 */
public class CollectionUtilities_size_3_SDUTest {

    @Test
    public void testSize() {
        // Null collection should return 0
        assertEquals("Null collection should have size 0", 0, CollectionUtilities.size(null));

        // Empty collection
        List<String> empty = Collections.emptyList();
        assertEquals("Empty collection should have size 0", 0, CollectionUtilities.size(empty));

        // Regular immutable list
        List<String> immutable = Arrays.asList("a", "b", "c");
        assertEquals("Immutable list should report correct size", 3, CollectionUtilities.size(immutable));

        // Mutable list – verify size changes are reflected
        List<Integer> mutable = new ArrayList<>(Arrays.asList(1, 2));
        assertEquals("Mutable list initial size", 2, CollectionUtilities.size(mutable));
        mutable.add(3);
        assertEquals("Mutable list after adding an element", 3, CollectionUtilities.size(mutable));

        // Synchronized collection wrapper (via java.util.Collections)
        Collection<Integer> sync = Collections.synchronizedCollection(
                new ArrayList<>(Arrays.asList(5, 6, 7)));
        assertEquals("Synchronized collection should report correct size", 3, CollectionUtilities.size(sync));

        // Collection wrapper from Cedar's CollectionsWrappers (if available)
        // The utility method is named wrapCollection in the current library version.
        Collection<Integer> cedarWrapper = CollectionsWrappers.wrapCollection(
                new ArrayList<>(Arrays.asList(9, 10)));
        assertEquals("Cedar CollectionsWrappers wrapper should report correct size", 2,
                CollectionUtilities.size(cedarWrapper));
    }
}
