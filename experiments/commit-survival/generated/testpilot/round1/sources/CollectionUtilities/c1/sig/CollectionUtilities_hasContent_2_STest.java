package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Tests for {@link CollectionUtilities#hasContent(java.util.Collection)}.
 */
public class CollectionUtilities_hasContent_2_STest {

    @Test
    public void testHasContent() {
        // null collection should be reported as having no content
        assertFalse("null collection should return false", CollectionUtilities.hasContent(null));

        // empty List
        List<String> emptyList = new ArrayList<>();
        assertFalse("empty List should return false", CollectionUtilities.hasContent(emptyList));

        // List with a non‑null element
        List<String> nonEmptyList = new ArrayList<>();
        nonEmptyList.add("element");
        assertTrue("List with an element should return true", CollectionUtilities.hasContent(nonEmptyList));

        // List containing only a null element – size is 1, so should be true
        List<Object> nullElementList = new ArrayList<>();
        nullElementList.add(null);
        assertTrue("List with a null element should return true", CollectionUtilities.hasContent(nullElementList));

        // empty Set
        Set<Integer> emptySet = new HashSet<>();
        assertFalse("empty Set should return false", CollectionUtilities.hasContent(emptySet));

        // Set with elements
        Set<Integer> nonEmptySet = new HashSet<>();
        nonEmptySet.add(42);
        assertTrue("Set with an element should return true", CollectionUtilities.hasContent(nonEmptySet));
    }
}
