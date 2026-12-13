package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Tests for {@link CollectionUtilities#size(Collection)}.
 */
public class CollectionUtilities_size_3_STest {

    @Test
    public void testSize() {
        // null collection should be treated as size 0
        assertEquals(0, CollectionUtilities.size(null));

        // empty collection
        List<String> emptyList = new ArrayList<>();
        assertEquals(0, CollectionUtilities.size(emptyList));

        // collection with several elements
        List<Integer> intList = Arrays.asList(1, 2, 3);
        assertEquals(3, CollectionUtilities.size(intList));

        // a Set with two distinct elements
        Set<String> set = new HashSet<>(Arrays.asList("a", "b"));
        assertEquals(2, CollectionUtilities.size(set));

        // Mockito mock to ensure the method delegates to Collection.size()
        @SuppressWarnings("unchecked")
        Collection<String> mockCollection = Mockito.mock(Collection.class);
        Mockito.when(mockCollection.size()).thenReturn(5);
        assertEquals(5, CollectionUtilities.size(mockCollection));
        Mockito.verify(mockCollection).size();
    }
}
