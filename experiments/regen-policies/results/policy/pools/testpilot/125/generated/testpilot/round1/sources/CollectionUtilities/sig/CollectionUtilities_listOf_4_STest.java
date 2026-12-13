package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

public class CollectionUtilities_listOf_4_STest {

    @Test
    public void testListOf() {
        // 1. Normal usage with several elements
        String[] src = new String[] { "alpha", "beta", "gamma" };
        List<String> list = CollectionUtilities.listOf(src);
        assertNotNull("list should not be null", list);
        assertEquals("list size should match source array length", src.length, list.size());
        for (int i = 0; i < src.length; i++) {
            assertEquals("element at index " + i + " should match source", src[i], list.get(i));
        }

        // Verify the returned list is mutable and independent from the source array
        list.add("delta");
        assertEquals("list should have grown after add", src.length + 1, list.size());
        assertEquals("new element should be at the end", "delta", list.get(list.size() - 1));
        assertEquals("source array should remain unchanged", 3, src.length);
        assertNull("source array should not contain the new element", 
                   java.util.Arrays.stream(src).filter("delta"::equals).findAny().orElse(null));

        // 2. Handling of null elements
        List<String> listWithNull = CollectionUtilities.listOf("first", null, "last");
        assertEquals("list with null should have size 3", 3, listWithNull.size());
        assertEquals("first element should be 'first'", "first", listWithNull.get(0));
        assertNull("second element should be null", listWithNull.get(1));
        assertEquals("third element should be 'last'", "last", listWithNull.get(2));

        // 3. Empty var‑args call returns an empty list (not null)
        List<Object> emptyList = CollectionUtilities.listOf();
        assertNotNull("empty list should not be null", emptyList);
        assertTrue("empty list should be empty", emptyList.isEmpty());
    }
}
