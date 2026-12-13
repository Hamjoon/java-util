package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link CollectionUtilities#size(Collection)}.
 */
public class CollectionUtilities_size_3_SDTest {

    @Test
    public void testSize() {
        // 1. Normal collection with elements
        List<String> list = new ArrayList<>();
        list.add("a");
        list.add("b");
        list.add("c");
        assertEquals("Size should match the number of elements", 3, CollectionUtilities.size(list));

        // 2. Empty collection
        Collection<Integer> empty = Collections.emptyList();
        assertEquals("Empty collection should return size 0", 0, CollectionUtilities.size(empty));

        // 3. Null collection – should be null‑safe and return 0
        assertEquals("Null collection should return size 0", 0, CollectionUtilities.size(null));

        // 4. Mocked collection – verify that size() is delegated correctly
        @SuppressWarnings("unchecked")
        Collection<String> mock = (Collection<String>) Mockito.mock(Collection.class);
        Mockito.when(mock.size()).thenReturn(42);

        int result = CollectionUtilities.size(mock);
        assertEquals("Mocked collection should return the stubbed size", 42, result);
        // Verify that size() was called exactly once
        Mockito.verify(mock, Mockito.times(1)).size();
    }
}
