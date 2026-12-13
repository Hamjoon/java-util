package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collection;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link CollectionUtilities#isEmpty(Collection)}.
 */
public class CollectionUtilities_isEmpty_1_SBDTest {

    @Test
    public void testIsEmpty() {
        // Null collection should be considered empty.
        assertTrue("null should be treated as empty", CollectionUtilities.isEmpty(null));

        // Real empty collection.
        List<String> emptyList = new ArrayList<>();
        assertTrue("empty list should be empty", CollectionUtilities.isEmpty(emptyList));

        // Real non‑empty collection.
        List<Integer> nonEmptyList = new ArrayList<>();
        nonEmptyList.add(42);
        assertFalse("list with elements should not be empty", CollectionUtilities.isEmpty(nonEmptyList));

        // Mocked collection that reports empty.
        @SuppressWarnings("unchecked")
        Collection<String> mockedEmpty = (Collection<String>) Mockito.mock(Collection.class);
        Mockito.when(mockedEmpty.isEmpty()).thenReturn(true);
        assertTrue("mocked collection reporting empty should be empty", CollectionUtilities.isEmpty(mockedEmpty));

        // Mocked collection that reports not empty.
        @SuppressWarnings("unchecked")
        Collection<String> mockedNotEmpty = (Collection<String>) Mockito.mock(Collection.class);
        Mockito.when(mockedNotEmpty.isEmpty()).thenReturn(false);
        assertFalse("mocked collection reporting not empty should not be empty", CollectionUtilities.isEmpty(mockedNotEmpty));
    }
}
