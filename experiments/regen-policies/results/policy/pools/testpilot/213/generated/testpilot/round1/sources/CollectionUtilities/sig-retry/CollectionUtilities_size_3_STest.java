package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.*;

public class CollectionUtilities_size_3_STest {

    @Test
    public void testSize() {
        // null collection should be treated as empty
        assertEquals(0, CollectionUtilities.size(null));

        // empty collection
        List<String> empty = new ArrayList<>();
        assertEquals(0, CollectionUtilities.size(empty));

        // collection with elements
        List<Integer> numbers = Arrays.asList(1, 2, 3);
        assertEquals(3, CollectionUtilities.size(numbers));

        // wrapped collection (should delegate correctly)
        // Using an unmodifiable view as a simple wrapper – it behaves like a normal collection
        Collection<Integer> wrapped = Collections.unmodifiableList(numbers);
        assertEquals(3, CollectionUtilities.size(wrapped));

        // mock collection – verify that size() is called exactly once
        @SuppressWarnings("unchecked")
        Collection<String> mock = (Collection<String>) Mockito.mock(Collection.class);
        Mockito.when(mock.size()).thenReturn(7);
        assertEquals(7, CollectionUtilities.size(mock));
        Mockito.verify(mock, Mockito.times(1)).size();
    }
}
