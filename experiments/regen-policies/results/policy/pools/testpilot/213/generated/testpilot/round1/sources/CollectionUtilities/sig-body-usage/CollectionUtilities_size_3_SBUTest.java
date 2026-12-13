package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collection;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;

/**
 * Tests for {@link CollectionUtilities#size(Collection)}.
 */
public class CollectionUtilities_size_3_SBUTest {

    @Test
    public void testSize() {
        // Null collection should be reported as size 0
        assertEquals("Null collection should have size 0", 0, CollectionUtilities.size(null));

        // Empty collection
        Collection<String> empty = Collections.emptyList();
        assertEquals("Empty collection should have size 0", 0, CollectionUtilities.size(empty));

        // Collection with elements
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        assertEquals("List with three elements should have size 3", 3, CollectionUtilities.size(list));

        // Modify collection and verify size updates
        list.add(4);
        assertEquals("List after adding an element should have size 4", 4, CollectionUtilities.size(list));
    }
}
