package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;

/**
 * Tests for {@link CollectionUtilities#hasContent(Collection)}.
 */
public class CollectionUtilities_hasContent_2_SDTest {

    @Test
    public void testHasContent() {
        // null reference → false
        assertFalse("null collection should return false", CollectionUtilities.hasContent(null));

        // empty collection → false
        Collection<String> empty = new ArrayList<>();
        assertFalse("empty collection should return false", CollectionUtilities.hasContent(empty));

        // collection with a single element → true
        Collection<Integer> singleton = Collections.singletonList(42);
        assertTrue("non‑empty collection should return true", CollectionUtilities.hasContent(singleton));

        // collection wrapper around an empty collection → false
        Collection<String> wrappedEmpty = Collections.unmodifiableCollection(empty);
        assertFalse("wrapped empty collection should return false", CollectionUtilities.hasContent(wrappedEmpty));

        // collection wrapper around a non‑empty collection → true
        Collection<String> wrappedNonEmpty = Collections.unmodifiableCollection(Collections.singletonList("test"));
        assertTrue("wrapped non‑empty collection should return true", CollectionUtilities.hasContent(wrappedNonEmpty));
    }
}
