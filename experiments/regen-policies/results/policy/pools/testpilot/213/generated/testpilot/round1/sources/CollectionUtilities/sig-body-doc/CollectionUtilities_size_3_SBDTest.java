package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.Arrays;
import java.util.HashSet;

/**
 * Tests for {@link CollectionUtilities#size(Collection)}.
 */
public class CollectionUtilities_size_3_SBDTest {

    @Test
    public void testSize() {
        // Null collection should yield 0
        assertEquals("Null collection should return size 0", 0, CollectionUtilities.size(null));

        // Regular List
        List<Integer> list = Arrays.asList(1, 2, 3);
        assertEquals("List size should be reported correctly", 3, CollectionUtilities.size(list));

        // Regular Set
        Set<String> set = new HashSet<>(Arrays.asList("a", "b"));
        assertEquals("Set size should be reported correctly", 2, CollectionUtilities.size(set));

        // Mocked collection to ensure the method delegates to size()
        @SuppressWarnings("unchecked")
        Collection<String> mock = (Collection<String>) Mockito.mock(Collection.class);
        Mockito.when(mock.size()).thenReturn(7);
        assertEquals("Mocked collection size should be returned", 7, CollectionUtilities.size(mock));
        Mockito.verify(mock, Mockito.times(1)).size();
    }
}
