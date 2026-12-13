package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;

/**
 * Tests for {@link CollectionUtilities#hasContent(Collection)}.
 */
public class CollectionUtilities_hasContent_2_SDTest {

    @Test
    public void testHasContent() {
        // null collection -> false
        assertFalse("null collection should have no content", CollectionUtilities.hasContent(null));

        // empty collection -> false
        Collection<String> empty = Collections.emptyList();
        assertFalse("empty collection should have no content", CollectionUtilities.hasContent(empty));

        // collection with a non‑null element -> true
        Collection<Integer> withElement = new ArrayList<>();
        withElement.add(42);
        assertTrue("collection with an element should have content", CollectionUtilities.hasContent(withElement));

        // collection containing only a null element -> true (null is still an element)
        Collection<Object> withNull = new ArrayList<>();
        withNull.add(null);
        assertTrue("collection containing null should be considered as having content", CollectionUtilities.hasContent(withNull));
    }
}
