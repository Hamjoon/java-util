package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_hasContent_2_SDTest {

    @Test
    public void testHasContent() {
        // null collection -> false
        assertFalse(CollectionUtilities.hasContent(null));

        // empty collection -> false
        List<String> emptyList = Collections.emptyList();
        assertFalse(CollectionUtilities.hasContent(emptyList));

        // collection with one non‑null element -> true
        List<Integer> oneItem = Arrays.asList(42);
        assertTrue(CollectionUtilities.hasContent(oneItem));

        // collection with a null element (size > 0) -> true
        List<Object> nullItem = Collections.singletonList(null);
        assertTrue(CollectionUtilities.hasContent(nullItem));

        // mutable collection that becomes empty after clear -> false
        List<String> mutable = new ArrayList<>(Arrays.asList("a", "b"));
        assertTrue(CollectionUtilities.hasContent(mutable));
        mutable.clear();
        assertFalse(CollectionUtilities.hasContent(mutable));

        // wrapped collection (using CollectionsWrappers) that contains elements -> true
        Set<String> originalSet = new HashSet<>(Arrays.asList("x"));
        Collection<String> wrapped = CollectionsWrappers.wrap(originalSet);
        assertTrue(CollectionUtilities.hasContent(wrapped));

        // wrapped empty collection -> false
        Set<String> emptySet = new HashSet<>();
        Collection<String> wrappedEmpty = CollectionsWrappers.wrap(emptySet);
        assertFalse(CollectionUtilities.hasContent(wrappedEmpty));
    }
}
