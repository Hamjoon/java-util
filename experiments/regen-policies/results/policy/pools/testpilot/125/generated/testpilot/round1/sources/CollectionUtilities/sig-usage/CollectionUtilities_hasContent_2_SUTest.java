package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link CollectionUtilities#hasContent(java.util.Collection)}.
 */
public class CollectionUtilities_hasContent_2_SUTest {

    @Test
    public void testHasContent() {
        // null collection -> false
        assertFalse("null collection should have no content", CollectionUtilities.hasContent(null));

        // empty collection -> false
        List<String> empty = Collections.emptyList();
        assertFalse("empty collection should have no content", CollectionUtilities.hasContent(empty));

        // collection with a non‑null element -> true
        List<String> withElement = new ArrayList<>();
        withElement.add("item");
        assertTrue("collection with an element should have content", CollectionUtilities.hasContent(withElement));

        // collection with a null element (size > 0) -> true
        List<String> withNull = new ArrayList<>();
        withNull.add(null);
        assertTrue("collection containing null but size > 0 should have content", CollectionUtilities.hasContent(withNull));
    }
}
