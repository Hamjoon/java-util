package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_hasContent_2_STest {

    @Test
    public void testHasContent() {
        // null collection → false
        assertFalse(CollectionUtilities.hasContent(null));

        // empty collections → false
        assertFalse(CollectionUtilities.hasContent(Collections.emptyList()));
        assertFalse(CollectionUtilities.hasContent(new ArrayList<>()));

        // non‑empty collection → true
        List<String> oneItem = Arrays.asList("item");
        assertTrue(CollectionUtilities.hasContent(oneItem));

        // collection containing only null elements is still non‑empty → true
        List<String> nullItem = Collections.singletonList(null);
        assertTrue(CollectionUtilities.hasContent(nullItem));

        // wrapped collection (via CollectionsWrappers) should behave the same
        Collection<String> wrapped = CollectionsWrappers.wrap(oneItem);
        assertTrue(CollectionUtilities.hasContent(wrapped));
    }
}
