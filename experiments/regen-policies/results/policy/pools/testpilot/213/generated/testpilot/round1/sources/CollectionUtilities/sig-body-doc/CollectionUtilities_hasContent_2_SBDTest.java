package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import org.mockito.Mockito;

public class CollectionUtilities_hasContent_2_SBDTest {

    @Test
    public void testHasContent() {
        // Null collection should return false
        assertFalse(CollectionUtilities.hasContent(null));

        // Empty collection should return false
        Collection<String> empty = Collections.emptyList();
        assertFalse(CollectionUtilities.hasContent(empty));

        // Collection with a single element should return true
        Collection<Integer> single = Arrays.asList(1);
        assertTrue(CollectionUtilities.hasContent(single));

        // Collection with multiple elements should also return true
        Collection<String> many = new ArrayList<>(Arrays.asList("a", "b", "c"));
        assertTrue(CollectionUtilities.hasContent(many));

        // Verify that a non‑null collection triggers isEmpty() exactly once
        Collection<Object> mock = Mockito.mock(Collection.class);
        Mockito.when(mock.isEmpty()).thenReturn(false);
        assertTrue(CollectionUtilities.hasContent(mock));
        Mockito.verify(mock, Mockito.times(1)).isEmpty();
    }
}
