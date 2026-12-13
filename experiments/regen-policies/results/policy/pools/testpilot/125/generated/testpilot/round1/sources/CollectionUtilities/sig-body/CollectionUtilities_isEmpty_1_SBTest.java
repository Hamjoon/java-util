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
import java.util.List;

/**
 * Tests for {@link CollectionUtilities#isEmpty(Collection)}.
 */
public class CollectionUtilities_isEmpty_1_SBTest {

    @Test
    public void testIsEmpty() {
        // null collection should be considered empty
        assertTrue("null collection must be empty", CollectionUtilities.isEmpty(null));

        // an explicitly empty collection
        List<String> emptyList = new ArrayList<>();
        assertTrue("empty list must be empty", CollectionUtilities.isEmpty(emptyList));

        // a non‑empty collection
        List<Integer> nonEmpty = Arrays.asList(1, 2, 3);
        assertFalse("non‑empty list must not be empty", CollectionUtilities.isEmpty(nonEmpty));

        // a wrapped empty collection (using CollectionsWrappers)
        Collection<String> wrappedEmpty = CollectionsWrappers.wrap(emptyList);
        assertTrue("wrapped empty collection must be empty", CollectionUtilities.isEmpty(wrappedEmpty));

        // a mocked collection to verify interaction
        @SuppressWarnings("unchecked")
        Collection<String> mockCollection = (Collection<String>) Mockito.mock(Collection.class);
        Mockito.when(mockCollection.isEmpty()).thenReturn(false);
        assertFalse("mocked non‑empty collection must not be empty", CollectionUtilities.isEmpty(mockCollection));
        // verify that isEmpty() was called exactly once
        Mockito.verify(mockCollection, Mockito.times(1)).isEmpty();
    }
}
