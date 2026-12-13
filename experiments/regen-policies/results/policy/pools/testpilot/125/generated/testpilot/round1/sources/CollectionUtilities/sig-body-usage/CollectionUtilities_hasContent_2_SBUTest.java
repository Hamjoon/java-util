package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class CollectionUtilities_hasContent_2_SBUTest {

    @Test
    public void testHasContent() {
        // null collection -> false
        assertFalse(CollectionUtilities.hasContent(null));

        // empty collection -> false
        List<String> empty = new ArrayList<>();
        assertFalse(CollectionUtilities.hasContent(empty));

        // collection with a non‑null element -> true
        List<String> withElement = new ArrayList<>();
        withElement.add("value");
        assertTrue(CollectionUtilities.hasContent(withElement));

        // collection containing only null elements -> true (isEmpty() is false)
        List<String> withNull = new ArrayList<>();
        withNull.add(null);
        assertTrue(CollectionUtilities.hasContent(withNull));

        // Mockito mock: verify that isEmpty() is consulted exactly once
        @SuppressWarnings("unchecked")
        Collection<String> mock = (Collection<String>) Mockito.mock(Collection.class);
        Mockito.when(mock.isEmpty()).thenReturn(false);
        assertTrue(CollectionUtilities.hasContent(mock));
        Mockito.verify(mock, Mockito.times(1)).isEmpty();
    }
}
