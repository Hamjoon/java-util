package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link CollectionUtilities#listOf(Object...)}.
 */
public class CollectionUtilities_listOf_4_SBDTest {

    @Test
    public void testListOf() {
        // 1. Normal usage – verify contents and order
        List<String> list = CollectionUtilities.listOf("alpha", "beta", "gamma");
        assertEquals("List should contain three elements", 3, list.size());
        assertEquals("First element should be 'alpha'", "alpha", list.get(0));
        assertEquals("Second element should be 'beta'",  "beta",  list.get(1));
        assertEquals("Third element should be 'gamma'", "gamma", list.get(2));

        // 2. Verify the list is unmodifiable
        try {
            list.add("delta");
            fail("Expected UnsupportedOperationException when adding to the list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // 3. Empty var‑args – should return an empty, unmodifiable list
        List<Integer> empty = CollectionUtilities.listOf();
        assertTrue("Empty var‑args should produce an empty list", empty.isEmpty());
        try {
            empty.add(1);
            fail("Expected UnsupportedOperationException when adding to the empty list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // 4. Null array argument – should also produce an empty, unmodifiable list
        @SuppressWarnings("unchecked")
        List<Object> nullList = CollectionUtilities.listOf((Object[]) null);
        assertTrue("Null array should produce an empty list", nullList.isEmpty());
        try {
            nullList.add(new Object());
            fail("Expected UnsupportedOperationException when adding to the null‑input list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
