package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import org.mockito.Mockito;

public class CollectionUtilities_hasContent_2_SBDUTest {

    @Test
    public void testHasContent() {
        // null collection -> false
        assertFalse(CollectionUtilities.hasContent(null));

        // empty collection -> false
        List<String> emptyList = new ArrayList<>();
        assertFalse(CollectionUtilities.hasContent(emptyList));

        // collection with elements -> true
        List<Integer> intList = Arrays.asList(1, 2, 3);
        assertTrue(CollectionUtilities.hasContent(intList));

        // another non‑empty collection (Set) -> true
        Set<String> stringSet = new HashSet<>(Collections.singleton("value"));
        assertTrue(CollectionUtilities.hasContent(stringSet));

        // mock collection that reports not empty -> true
        @SuppressWarnings("unchecked")
        Collection<String> mockNotEmpty = (Collection<String>) Mockito.mock(Collection.class);
        Mockito.when(mockNotEmpty.isEmpty()).thenReturn(false);
        assertTrue(CollectionUtilities.hasContent(mockNotEmpty));

        // mock collection that reports empty -> false
        @SuppressWarnings("unchecked")
        Collection<String> mockEmpty = (Collection<String>) Mockito.mock(Collection.class);
        Mockito.when(mockEmpty.isEmpty()).thenReturn(true);
        assertFalse(CollectionUtilities.hasContent(mockEmpty));
    }
}
