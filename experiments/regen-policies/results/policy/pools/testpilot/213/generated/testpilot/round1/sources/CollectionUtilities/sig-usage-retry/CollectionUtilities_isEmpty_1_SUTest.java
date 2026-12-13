package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Tests for {@link CollectionUtilities#isEmpty(Collection)}.
 */
public class CollectionUtilities_isEmpty_1_SUTest {

    @Test
    public void testIsEmpty() {
        // 1. Null collection should be considered empty.
        assertTrue("null collection must be reported as empty", CollectionUtilities.isEmpty(null));

        // 2. An actual empty collection should be reported as empty.
        List<String> emptyList = new ArrayList<>();
        assertTrue("empty list must be reported as empty", CollectionUtilities.isEmpty(emptyList));

        // 3. A non‑empty collection must be reported as non‑empty.
        List<Integer> nonEmpty = new ArrayList<>(Arrays.asList(1, 2, 3));
        assertFalse("non‑empty list must be reported as non‑empty", CollectionUtilities.isEmpty(nonEmpty));

        // 4. Verify that a mock collection's isEmpty() method is invoked exactly once.
        @SuppressWarnings("unchecked")
        Collection<String> mockEmpty = (Collection<String>) Mockito.mock(Collection.class);
        Mockito.when(mockEmpty.isEmpty()).thenReturn(true);
        assertTrue("mock returning true must be reported as empty", CollectionUtilities.isEmpty(mockEmpty));
        Mockito.verify(mockEmpty, Mockito.times(1)).isEmpty();

        // 5. Verify behavior when the mock reports false.
        @SuppressWarnings("unchecked")
        Collection<String> mockNotEmpty = (Collection<String>) Mockito.mock(Collection.class);
        Mockito.when(mockNotEmpty.isEmpty()).thenReturn(false);
        assertFalse("mock returning false must be reported as non‑empty", CollectionUtilities.isEmpty(mockNotEmpty));
        Mockito.verify(mockNotEmpty, Mockito.times(1)).isEmpty();

        // 6. Ensure that a wrapped empty collection (via CollectionsWrappers) is also recognised.
        // CollectionsWrappers.wrap expects a Collection, not a List, so we cast the List to Collection.
        Collection<String> wrappedEmpty = CollectionsWrappers.wrap((Collection<String>) emptyList);
        assertTrue("wrapped empty collection must be reported as empty", CollectionUtilities.isEmpty(wrappedEmpty));
    }
}
