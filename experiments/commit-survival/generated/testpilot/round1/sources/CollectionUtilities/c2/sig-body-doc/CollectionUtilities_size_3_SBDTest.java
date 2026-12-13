package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Collections;
import org.mockito.Mockito;

public class CollectionUtilities_size_3_SBDTest {

    @Test
    public void testSize() {
        // Null collection should return 0
        assertEquals(0, CollectionUtilities.size(null));

        // Empty collection should return 0
        Collection<String> empty = Collections.emptyList();
        assertEquals(0, CollectionUtilities.size(empty));

        // Non‑empty collection should return its size
        Collection<Integer> numbers = new ArrayList<>();
        numbers.add(10);
        numbers.add(20);
        numbers.add(30);
        assertEquals(3, CollectionUtilities.size(numbers));

        // Verify that a non‑null collection's size() method is actually invoked
        @SuppressWarnings("unchecked")
        Collection<String> mockCollection = Mockito.mock(Collection.class);
        Mockito.when(mockCollection.size()).thenReturn(7);
        assertEquals(7, CollectionUtilities.size(mockCollection));
        Mockito.verify(mockCollection).size();
    }
}
