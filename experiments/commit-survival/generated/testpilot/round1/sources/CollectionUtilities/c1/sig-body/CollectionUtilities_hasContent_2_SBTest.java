package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collection;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

public class CollectionUtilities_hasContent_2_SBTest {

    @Test
    public void testHasContent() {
        // null collection should return false
        assertFalse(CollectionUtilities.hasContent(null));

        // empty collection should return false
        List<String> empty = new ArrayList<>();
        assertFalse(CollectionUtilities.hasContent(empty));

        // collection with elements should return true
        List<Integer> numbers = Arrays.asList(1, 2, 3);
        assertTrue(CollectionUtilities.hasContent(numbers));

        // collection containing a null element is still non‑empty, should return true
        List<Object> withNull = Collections.singletonList(null);
        assertTrue(CollectionUtilities.hasContent(withNull));

        // mock a collection that reports non‑empty
        @SuppressWarnings("unchecked")
        Collection<String> mockNonEmpty = (Collection<String>) Mockito.mock(Collection.class);
        Mockito.when(mockNonEmpty.isEmpty()).thenReturn(false);
        assertTrue(CollectionUtilities.hasContent(mockNonEmpty));

        // mock a collection that reports empty
        @SuppressWarnings("unchecked")
        Collection<String> mockEmpty = (Collection<String>) Mockito.mock(Collection.class);
        Mockito.when(mockEmpty.isEmpty()).thenReturn(true);
        assertFalse(CollectionUtilities.hasContent(mockEmpty));
    }
}
