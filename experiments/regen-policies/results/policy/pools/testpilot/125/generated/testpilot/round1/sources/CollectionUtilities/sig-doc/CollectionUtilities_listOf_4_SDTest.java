package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.List;

public class CollectionUtilities_listOf_4_SDTest {

    @Test
    public void testListOf() {
        // Normal usage – list contains the supplied elements in order
        List<String> list = CollectionUtilities.listOf("A", "B", "C");
        assertEquals(3, list.size());
        assertThat(list, Matchers.contains("A", "B", "C"));

        // The returned list must be unmodifiable
        try {
            list.add("D");
            fail("Expected UnsupportedOperationException when adding to an unmodifiable list");
        } catch (UnsupportedOperationException ignored) {
        }

        // Empty list when called with no arguments
        List<Integer> empty = CollectionUtilities.listOf();
        assertTrue(empty.isEmpty());
        try {
            empty.add(1);
            fail("Expected UnsupportedOperationException when adding to an empty unmodifiable list");
        } catch (UnsupportedOperationException ignored) {
        }

        // Empty list when the var‑args array itself is null
        List<String> nullArray = CollectionUtilities.listOf((String[]) null);
        assertTrue(nullArray.isEmpty());

        // Null element in the array should cause a NullPointerException
        try {
            CollectionUtilities.listOf("X", null, "Y");
            fail("Expected NullPointerException when an element in the array is null");
        } catch (NullPointerException ignored) {
        }
    }
}
