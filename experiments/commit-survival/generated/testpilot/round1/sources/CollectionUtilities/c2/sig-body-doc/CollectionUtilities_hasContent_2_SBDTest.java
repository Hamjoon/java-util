package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_hasContent_2_SBDTest {

    @Test
    public void testHasContent() {
        // Case 1: null collection should be considered as having no content
        Collection<?> nullCollection = null;
        assertFalse("null collection should return false", CollectionUtilities.hasContent(nullCollection));

        // Case 2: empty collection should be considered as having no content
        Collection<String> emptyList = new ArrayList<>();
        assertFalse("empty collection should return false", CollectionUtilities.hasContent(emptyList));

        // Case 3: collection with a single element should have content
        Collection<Integer> singleItem = new ArrayList<>();
        singleItem.add(42);
        assertTrue("collection with one element should return true", CollectionUtilities.hasContent(singleItem));

        // Case 4: collection with multiple elements should have content
        Collection<String> manyItems = new LinkedList<>();
        manyItems.add("a");
        manyItems.add("b");
        manyItems.add("c");
        assertTrue("collection with multiple elements should return true", CollectionUtilities.hasContent(manyItems));

        // Case 5: a mocked collection that reports non‑empty should be treated as having content
        @SuppressWarnings("unchecked")
        Collection<Object> mocked = org.mockito.Mockito.mock(Collection.class);
        org.mockito.Mockito.when(mocked.isEmpty()).thenReturn(false);
        assertTrue("mocked non‑empty collection should return true", CollectionUtilities.hasContent(mocked));

        // Case 6: a mocked collection that reports empty should be treated as having no content
        @SuppressWarnings("unchecked")
        Collection<Object> mockedEmpty = org.mockito.Mockito.mock(Collection.class);
        org.mockito.Mockito.when(mockedEmpty.isEmpty()).thenReturn(true);
        assertFalse("mocked empty collection should return false", CollectionUtilities.hasContent(mockedEmpty));
    }
}
