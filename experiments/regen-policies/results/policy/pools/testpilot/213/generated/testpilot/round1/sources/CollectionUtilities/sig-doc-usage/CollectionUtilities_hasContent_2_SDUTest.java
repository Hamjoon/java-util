package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Collection;

/**
 * Unit tests for {@link CollectionUtilities#hasContent(Collection)}.
 */
public class CollectionUtilities_hasContent_2_SDUTest {

    @Test
    public void testHasContent() {
        // null collection → false
        assertFalse("null collection should have no content", CollectionUtilities.hasContent(null));

        // empty collection → false
        assertFalse("empty collection should have no content", CollectionUtilities.hasContent(Collections.emptyList()));

        // collection with a non‑null element → true
        List<String> oneItem = Arrays.asList("element");
        assertTrue("collection with one element should have content", CollectionUtilities.hasContent(oneItem));

        // collection containing a null element (size > 0) → true
        List<Object> nullItem = Collections.singletonList(null);
        assertTrue("collection with a null element should still be considered having content", CollectionUtilities.hasContent(nullItem));

        // collection wrapped by CollectionsWrappers (still non‑empty) → true
        Collection<String> wrapped = CollectionsWrappers.unmodifiableCollection(oneItem);
        assertTrue("wrapped non‑empty collection should have content", CollectionUtilities.hasContent(wrapped));

        // mock collection: size() returns 1, isEmpty() returns false → true
        @SuppressWarnings("unchecked")
        Collection<String> mockCol = (Collection<String>) Mockito.mock(Collection.class);
        Mockito.when(mockCol.isEmpty()).thenReturn(false);
        Mockito.when(mockCol.size()).thenReturn(1);
        assertTrue("mocked non‑empty collection should have content", CollectionUtilities.hasContent(mockCol));
        // verify that the method consulted the collection (size or isEmpty)
        Mockito.verify(mockCol).isEmpty();
    }
}
