package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class CollectionUtilities_hasContent_2_SBTest {

    @Test
    public void testHasContent() {
        // null collection should return false
        assertFalse(CollectionUtilities.hasContent(null));

        // empty collection should return false
        assertFalse(CollectionUtilities.hasContent(java.util.Collections.emptyList()));

        // collection with a non‑null element should return true
        java.util.List<String> nonEmpty = new java.util.ArrayList<>();
        nonEmpty.add("element");
        assertTrue(CollectionUtilities.hasContent(nonEmpty));

        // collection containing only a null element is still non‑empty, should return true
        java.util.List<Object> nullElement = new java.util.ArrayList<>();
        nullElement.add(null);
        assertTrue(CollectionUtilities.hasContent(nullElement));
    }
}
