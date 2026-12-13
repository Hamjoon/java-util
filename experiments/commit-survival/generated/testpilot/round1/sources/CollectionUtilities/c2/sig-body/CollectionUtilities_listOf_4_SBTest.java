package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CollectionUtilities_listOf_4_SBTest {

    @Test
    public void testListOf() {
        // 1. Null var‑args should yield an empty, unmodifiable list
        List<String> nullList = CollectionUtilities.listOf((String[]) null);
        assertNotNull("List should not be null", nullList);
        assertTrue("List should be empty when var‑args are null", nullList.isEmpty());
        try {
            nullList.add("x");
            fail("Expected UnsupportedOperationException when adding to null‑list");
        } catch (UnsupportedOperationException ignored) {
        }

        // 2. Empty var‑args should also yield an empty, unmodifiable list
        List<Integer> emptyList = CollectionUtilities.listOf();
        assertNotNull("List should not be null", emptyList);
        assertTrue("List should be empty when var‑args are empty", emptyList.isEmpty());
        try {
            emptyList.add(1);
            fail("Expected UnsupportedOperationException when adding to empty list");
        } catch (UnsupportedOperationException ignored) {
        }

        // 3. Normal usage – items are present in order and list is unmodifiable
        List<String> list = CollectionUtilities.listOf("a", "b", "c");
        assertThat("List should contain the supplied elements in order",
                list, Matchers.contains("a", "b", "c"));
        assertEquals("List size should match number of supplied elements", 3, list.size());

        try {
            list.remove(0);
            fail("Expected UnsupportedOperationException when removing from list");
        } catch (UnsupportedOperationException ignored) {
        }
    }
}
