package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CollectionUtilities_hasContent_2_STest {

    @Test
    public void testHasContent() {
        // null collection -> false
        assertFalse(CollectionUtilities.hasContent(null));

        // empty collection -> false
        assertFalse(CollectionUtilities.hasContent(Collections.emptyList()));

        // newly created list with no elements -> false
        List<String> emptyList = new ArrayList<>();
        assertFalse(CollectionUtilities.hasContent(emptyList));

        // list with a non‑null element -> true
        emptyList.add("element");
        assertTrue(CollectionUtilities.hasContent(emptyList));

        // list that contains only a null element -> true (size > 0)
        List<Object> nullElementList = new ArrayList<>();
        nullElementList.add(null);
        assertTrue(CollectionUtilities.hasContent(nullElementList));
    }
}
