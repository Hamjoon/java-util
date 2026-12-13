package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Tests for {@link CollectionUtilities#listOf(Object...)}.
 */
public class CollectionUtilities_listOf_4_SDTest {

    @Test
    public void testListOf() {
        // 1. Normal usage – elements are present in order
        List<String> list = CollectionUtilities.listOf("A", "B", "C");
        assertThat(list, Matchers.contains("A", "B", "C"));
        assertEquals(3, list.size());

        // 2. The returned list must be unmodifiable
        try {
            list.add("D");
            fail("Expected UnsupportedOperationException when adding to the list");
        } catch (UnsupportedOperationException ignored) {
        }

        // 3. Empty var‑args returns an unmodifiable empty list
        List<Object> empty = CollectionUtilities.listOf();
        assertTrue(empty.isEmpty());
        try {
            empty.add(new Object());
            fail("Expected UnsupportedOperationException when adding to the empty list");
        } catch (UnsupportedOperationException ignored) {
        }

        // 4. Null array argument is treated as empty
        List<Object> nullArray = CollectionUtilities.listOf((Object[]) null);
        assertTrue(nullArray.isEmpty());

        // 5. Null element inside the array is allowed – verify it appears in the list
        List<String> listWithNull = CollectionUtilities.listOf("X", null, "Y");
        assertThat(listWithNull, Matchers.contains("X", null, "Y"));
        assertEquals(3, listWithNull.size());

        // 5b. The list containing a null element must also be unmodifiable
        try {
            listWithNull.add("Z");
            fail("Expected UnsupportedOperationException when adding to a list that contains null");
        } catch (UnsupportedOperationException ignored) {
        }
    }
}
