package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import org.mockito.Mockito;

public class CollectionUtilities_size_3_SBTest {

    @Test
    public void testSize() {
        // Null collection should return 0
        assertEquals(0, CollectionUtilities.size(null));

        // Empty collection should return 0
        List<String> empty = Collections.emptyList();
        assertEquals(0, CollectionUtilities.size(empty));

        // Non‑empty collection should return its size
        List<Integer> numbers = Arrays.asList(1, 2, 3);
        assertEquals(3, CollectionUtilities.size(numbers));

        // Verify that the method delegates to Collection.size() exactly once
        Collection<String> mockCol = Mockito.mock(Collection.class);
        Mockito.when(mockCol.size()).thenReturn(5);
        int sizeFromMock = CollectionUtilities.size(mockCol);
        assertEquals(5, sizeFromMock);
        Mockito.verify(mockCol, Mockito.times(1)).size();
    }
}
