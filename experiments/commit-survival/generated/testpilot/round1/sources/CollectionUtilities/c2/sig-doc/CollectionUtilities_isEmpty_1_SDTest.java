package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Collections;

public class CollectionUtilities_isEmpty_1_SDTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue("null collection must be reported as empty", CollectionUtilities.isEmpty(null));

        // an explicitly empty collection should be reported as empty
        Collection<String> emptyList = Collections.emptyList();
        assertTrue("empty collection must be reported as empty", CollectionUtilities.isEmpty(emptyList));

        // a mutable empty collection should also be reported as empty
        Collection<Integer> mutableEmpty = new ArrayList<>();
        assertTrue("mutable empty collection must be reported as empty", CollectionUtilities.isEmpty(mutableEmpty));

        // a collection with a single element must not be reported as empty
        Collection<String> oneItem = new ArrayList<>();
        oneItem.add("item");
        assertFalse("non‑empty collection must be reported as not empty", CollectionUtilities.isEmpty(oneItem));

        // a collection with multiple elements must not be reported as empty
        Collection<Integer> manyItems = new ArrayList<>();
        manyItems.add(1);
        manyItems.add(2);
        manyItems.add(3);
        assertFalse("collection with several items must be reported as not empty", CollectionUtilities.isEmpty(manyItems));
    }
}
