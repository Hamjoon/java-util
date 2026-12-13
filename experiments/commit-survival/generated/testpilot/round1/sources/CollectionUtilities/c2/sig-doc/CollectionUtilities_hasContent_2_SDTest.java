package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collection;
import java.util.ArrayList;

/**
 * Tests for {@link CollectionUtilities#hasContent(java.util.Collection)}.
 */
public class CollectionUtilities_hasContent_2_SDTest {

    @Test
    public void testHasContent() {
        // null should be treated as empty → false
        assertFalse("null collection should have no content", CollectionUtilities.hasContent(null));

        // empty collection → false
        Collection<String> empty = new ArrayList<>();
        assertFalse("empty collection should have no content", CollectionUtilities.hasContent(empty));

        // collection with a single element → true
        Collection<Integer> oneItem = new ArrayList<>();
        oneItem.add(42);
        assertTrue("collection with one element should have content", CollectionUtilities.hasContent(oneItem));

        // mock a non‑empty collection
        @SuppressWarnings("unchecked")
        Collection<Object> mockNonEmpty = (Collection<Object>) Mockito.mock(Collection.class);
        Mockito.when(mockNonEmpty.isEmpty()).thenReturn(false);
        Mockito.when(mockNonEmpty.size()).thenReturn(3);
        assertTrue("mocked non‑empty collection should have content", CollectionUtilities.hasContent(mockNonEmpty));

        // mock an empty collection
        @SuppressWarnings("unchecked")
        Collection<Object> mockEmpty = (Collection<Object>) Mockito.mock(Collection.class);
        Mockito.when(mockEmpty.isEmpty()).thenReturn(true);
        Mockito.when(mockEmpty.size()).thenReturn(0);
        assertFalse("mocked empty collection should have no content", CollectionUtilities.hasContent(mockEmpty));
    }
}
