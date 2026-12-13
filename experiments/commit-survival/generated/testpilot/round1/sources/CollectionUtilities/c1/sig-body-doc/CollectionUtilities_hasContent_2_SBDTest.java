package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;

public class CollectionUtilities_hasContent_2_SBDTest {

    @Test
    public void testHasContent() {
        // null should be reported as having no content
        assertFalse(CollectionUtilities.hasContent(null));

        // empty collections (ArrayList, HashSet) should be reported as having no content
        Collection<String> emptyList = new ArrayList<>();
        Collection<String> emptySet = new HashSet<>();
        assertFalse(CollectionUtilities.hasContent(emptyList));
        assertFalse(CollectionUtilities.hasContent(emptySet));

        // collections with at least one element should be reported as having content
        emptyList.add("element");
        assertTrue(CollectionUtilities.hasContent(emptyList));

        // using a Mockito mock to verify the null‑check short‑circuit and the isEmpty() call
        @SuppressWarnings("unchecked")
        Collection<String> mockCollection = (Collection<String>) Mockito.mock(Collection.class);
        // mock is not null, stub isEmpty() to return false → hasContent should be true
        Mockito.when(mockCollection.isEmpty()).thenReturn(false);
        assertTrue(CollectionUtilities.hasContent(mockCollection));

        // stub isEmpty() to return true → hasContent should be false
        Mockito.when(mockCollection.isEmpty()).thenReturn(true);
        assertFalse(CollectionUtilities.hasContent(mockCollection));
    }
}
