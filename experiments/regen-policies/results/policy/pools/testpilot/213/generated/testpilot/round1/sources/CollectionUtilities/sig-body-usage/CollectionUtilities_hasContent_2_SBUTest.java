package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link CollectionUtilities#hasContent(java.util.Collection)}.
 */
public class CollectionUtilities_hasContent_2_SBUTest {

    @Test
    public void testHasContent() {
        // null collection should be reported as having no content
        assertFalse(CollectionUtilities.hasContent(null));

        // empty collection should be reported as having no content
        assertFalse(CollectionUtilities.hasContent(Collections.emptyList()));

        // collection with a non‑null element should be reported as having content
        List<String> nonEmpty = new ArrayList<>();
        nonEmpty.add("element");
        assertTrue(CollectionUtilities.hasContent(nonEmpty));

        // collection containing only a null element is still non‑empty, thus has content
        List<String> nullElement = new ArrayList<>();
        nullElement.add(null);
        assertTrue(CollectionUtilities.hasContent(nullElement));
    }
}
