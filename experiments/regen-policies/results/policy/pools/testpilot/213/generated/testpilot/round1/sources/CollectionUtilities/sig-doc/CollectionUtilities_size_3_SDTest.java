package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Collection;

public class CollectionUtilities_size_3_SDTest {

    @Test
    public void testSize() {
        // Test null collection returns 0
        assertEquals("Null collection should return size 0", 0, CollectionUtilities.size(null));

        // Test non‑null collection returns its actual size
        Collection<String> list = new ArrayList<>();
        assertEquals("Empty collection should return size 0", 0, CollectionUtilities.size(list));

        list.add("one");
        list.add("two");
        list.add("three");
        assertEquals("Collection with three elements should return size 3", 3, CollectionUtilities.size(list));
    }
}
