package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Arrays;

public class CollectionUtilities_size_3_SBDTest {

    @Test
    public void testSize() {
        // Null collection should be treated as empty.
        assertEquals("Null collection should return 0", 0, CollectionUtilities.size(null));

        // Empty collection returns 0.
        List<String> empty = Collections.emptyList();
        assertEquals("Empty collection should return 0", 0, CollectionUtilities.size(empty));

        // Non‑empty collection returns its actual size.
        List<Integer> numbers = Arrays.asList(1, 2, 3, 4);
        assertEquals("List size should be 4", 4, CollectionUtilities.size(numbers));

        // Verify that the method delegates to the collection's size() when the collection is not null.
        @SuppressWarnings("unchecked")
        Collection<String> mock = (Collection<String>) Mockito.mock(Collection.class);
        Mockito.when(mock.size()).thenReturn(7);
        int mockedSize = CollectionUtilities.size(mock);
        assertEquals("Mocked collection should return the stubbed size", 7, mockedSize);
        Mockito.verify(mock).size();
    }
}
