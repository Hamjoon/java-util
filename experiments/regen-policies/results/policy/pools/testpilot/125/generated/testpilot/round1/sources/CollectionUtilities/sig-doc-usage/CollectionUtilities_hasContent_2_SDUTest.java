package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Collection;

/**
 * Tests for {@link CollectionUtilities#hasContent(Collection)}.
 */
public class CollectionUtilities_hasContent_2_SDUTest {

    @Test
    public void testHasContent() {
        // null reference – should be false
        assertFalse(CollectionUtilities.hasContent(null));

        // empty collection – should be false
        assertFalse(CollectionUtilities.hasContent(Collections.emptyList()));

        // collection with a non‑null element – should be true
        List<String> nonEmpty = new ArrayList<>();
        nonEmpty.add("element");
        assertTrue(CollectionUtilities.hasContent(nonEmpty));

        // collection that contains a null element – size > 0, so should be true
        List<Object> containsNull = new ArrayList<>();
        containsNull.add(null);
        assertTrue(CollectionUtilities.hasContent(containsNull));

        // unmodifiable wrapper around a non‑empty collection – should be true
        Collection<String> wrappedNonEmpty = CollectionsWrappers.unmodifiableCollection(nonEmpty);
        assertTrue(CollectionUtilities.hasContent(wrappedNonEmpty));

        // unmodifiable wrapper around an empty collection – should be false
        Collection<String> wrappedEmpty = CollectionsWrappers.unmodifiableCollection(Collections.emptyList());
        assertFalse(CollectionUtilities.hasContent(wrappedEmpty));
    }
}
