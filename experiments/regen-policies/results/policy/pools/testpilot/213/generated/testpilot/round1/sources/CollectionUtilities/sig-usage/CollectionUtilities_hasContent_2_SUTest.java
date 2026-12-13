package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_hasContent_2_SUTest {

    @Test
    public void testHasContent() {
        // null collection should be considered as having no content
        assertFalse("null collection should return false", CollectionUtilities.hasContent(null));

        // empty collection should be considered as having no content
        Collection<Object> empty = Collections.emptyList();
        assertFalse("empty collection should return false", CollectionUtilities.hasContent(empty));

        // collection with a non‑null element should have content
        Collection<String> withOne = Arrays.asList("element");
        assertTrue("collection with one element should return true", CollectionUtilities.hasContent(withOne));

        // collection containing only null elements is still non‑empty, thus has content
        Collection<Object> nullElements = new ArrayList<>();
        nullElements.add(null);
        assertTrue("collection with null element should return true", CollectionUtilities.hasContent(nullElements));

        // collection with multiple elements, mixed null and non‑null, should have content
        Collection<String> mixed = new ArrayList<>();
        mixed.add(null);
        mixed.add("text");
        assertTrue("collection with mixed elements should return true", CollectionUtilities.hasContent(mixed));
    }
}
