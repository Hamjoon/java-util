package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

public class CollectionUtilities_listOf_4_SDTest {

    @Test
    public void testListOf() {
        // 1. Normal usage with several elements
        List<String> list = CollectionUtilities.listOf("alpha", "beta", "gamma");
        assertEquals("List should contain three elements", 3, list.size());
        assertThat("Elements should be in the supplied order",
                list, contains("alpha", "beta", "gamma"));

        // Verify mutability – the list returned by listOf should be modifiable
        list.add("delta");
        assertEquals("After adding an element the size should increase", 4, list.size());
        assertEquals("The newly added element should be at the end", "delta", list.get(3));

        // 2. Empty var‑args should produce an empty list (not null)
        List<Integer> empty = CollectionUtilities.listOf();
        assertNotNull("Empty var‑args should return a non‑null list", empty);
        assertTrue("List should be empty", empty.isEmpty());

        // 3. Null element handling – null values are allowed and preserved
        List<String> withNull = CollectionUtilities.listOf((String) null);
        assertEquals("List should contain exactly one element", 1, withNull.size());
        assertNull("The element should be null", withNull.get(0));

        // 4. Mixed types via generic inference (using Object)
        List<Object> mixed = CollectionUtilities.listOf((Object) "text", 42, null);
        assertEquals(3, mixed.size());
        assertThat(mixed, contains("text", 42, null));
    }
}
