package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class CollectionUtilities_hasContent_2_STest {

    @Test
    public void testHasContent() {
        // 1. Non‑null collection with at least one non‑null element → true
        List<String> listWithElements = new ArrayList<>(Arrays.asList("a", "b"));
        assertTrue("Collection with elements should have content",
                CollectionUtilities.hasContent(listWithElements));

        // 2. Non‑null collection that contains only null elements → true (still not empty)
        List<Object> listWithOnlyNull = new ArrayList<>(Collections.singletonList(null));
        assertTrue("Collection containing only null should have content",
                CollectionUtilities.hasContent(listWithOnlyNull));

        // 3. Empty collection → false
        List<Integer> emptyList = new ArrayList<>();
        assertFalse("Empty collection should not have content",
                CollectionUtilities.hasContent(emptyList));

        // 4. Null reference → false
        Collection<?> nullCollection = null;
        assertFalse("Null collection should not have content",
                CollectionUtilities.hasContent(nullCollection));

        // 5. A collection wrapper (using java.util.Collections) that delegates to a non‑empty list → true
        Collection<String> wrapped = Collections.unmodifiableCollection(listWithElements);
        assertTrue("Wrapped non‑empty collection should have content",
                CollectionUtilities.hasContent(wrapped));

        // 6. A collection wrapper that delegates to an empty list → false
        Collection<Integer> wrappedEmpty = Collections.unmodifiableCollection(emptyList);
        assertFalse("Wrapped empty collection should not have content",
                CollectionUtilities.hasContent(wrappedEmpty));
    }
}
