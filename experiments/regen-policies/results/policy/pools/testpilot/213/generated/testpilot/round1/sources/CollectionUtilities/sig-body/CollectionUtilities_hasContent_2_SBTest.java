package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_hasContent_2_SBTest {

    @Test
    public void testHasContent() {
        // null collection → false
        assertFalse(CollectionUtilities.hasContent(null));

        // empty collection → false
        List<String> empty = new ArrayList<>();
        assertFalse(CollectionUtilities.hasContent(empty));

        // non‑empty collection → true
        List<String> list = new ArrayList<>();
        list.add("item");
        assertTrue(CollectionUtilities.hasContent(list));

        // unmodifiable wrapper around a non‑empty collection → true
        List<String> unmod = CollectionsWrappers.unmodifiableList(list);
        assertTrue(CollectionUtilities.hasContent(unmod));

        // unmodifiable wrapper around an empty collection → false
        List<String> emptyUnmod = CollectionsWrappers.unmodifiableList(new ArrayList<>());
        assertFalse(CollectionUtilities.hasContent(emptyUnmod));
    }
}
