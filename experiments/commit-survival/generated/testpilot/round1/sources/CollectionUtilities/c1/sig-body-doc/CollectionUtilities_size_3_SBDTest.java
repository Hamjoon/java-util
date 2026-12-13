package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import org.mockito.Mockito;
import java.util.Collection;

public class CollectionUtilities_size_3_SBDTest {

    @Test
    public void testSize() {
        // Null collection should be treated as size 0
        assertEquals(0, CollectionUtilities.size(null));

        // Empty collection should return 0
        List<String> emptyList = new ArrayList<>();
        assertEquals(0, CollectionUtilities.size(emptyList));

        // Non‑empty collection should return its actual size
        List<Integer> numbers = Arrays.asList(1, 2, 3);
        assertEquals(3, CollectionUtilities.size(numbers));

        // Verify behavior with a mocked collection
        Collection<String> mockCollection = Mockito.mock(Collection.class);
        Mockito.when(mockCollection.size()).thenReturn(5);
        assertEquals(5, CollectionUtilities.size(mockCollection));
        // Ensure the size() method was actually invoked
        Mockito.verify(mockCollection).size();
    }
}
