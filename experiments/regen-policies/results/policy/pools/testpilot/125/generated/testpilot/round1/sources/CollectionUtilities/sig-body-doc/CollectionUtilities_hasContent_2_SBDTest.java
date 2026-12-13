package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.*;

public class CollectionUtilities_hasContent_2_SBDTest {

    @Test
    public void testHasContent() {
        // null reference should be reported as having no content
        assertFalse("null collection must return false", CollectionUtilities.hasContent(null));

        // an empty collection should also return false
        Collection<String> empty = Collections.emptyList();
        assertFalse("empty collection must return false", CollectionUtilities.hasContent(empty));

        // a collection with at least one element must return true
        Collection<Integer> populated = Arrays.asList(1, 2, 3);
        assertTrue("non‑empty collection must return true", CollectionUtilities.hasContent(populated));

        // verify that the method is null‑safe and only calls isEmpty() when the collection is non‑null
        @SuppressWarnings("unchecked")
        Collection<String> mock = (Collection<String>) Mockito.mock(Collection.class);
        Mockito.when(mock.isEmpty()).thenReturn(false);
        assertTrue("mocked non‑empty collection must return true", CollectionUtilities.hasContent(mock));
        Mockito.verify(mock).isEmpty();
    }
}
