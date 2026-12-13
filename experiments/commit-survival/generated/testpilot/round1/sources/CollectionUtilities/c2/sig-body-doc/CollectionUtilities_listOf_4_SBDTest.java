package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.Arrays;
import java.util.Collections;
import java.util.ArrayList;

/**
 * Tests for {@link CollectionUtilities#listOf(Object[])}.
 */
public class CollectionUtilities_listOf_4_SBDTest {

    @Test
    public void testListOf() {
        // 1. No arguments -> empty unmodifiable list
        List<String> empty = CollectionUtilities.listOf();
        assertNotNull(empty);
        assertTrue(empty.isEmpty());
        try {
            empty.add("x");
            fail("Expected UnsupportedOperationException for add on empty list");
        } catch (UnsupportedOperationException ignored) {}

        // 2. Null var‑args array -> also empty unmodifiable list
        List<Integer> nullList = CollectionUtilities.listOf((Integer[]) null);
        assertNotNull(nullList);
        assertTrue(nullList.isEmpty());
        try {
            nullList.remove(0);
            fail("Expected UnsupportedOperationException for remove on null‑array list");
        } catch (UnsupportedOperationException ignored) {}

        // 3. Normal usage with several elements
        String a = "alpha";
        String b = "beta";
        String c = "gamma";
        List<String> list = CollectionUtilities.listOf(a, b, c);
        // Verify contents and order
        assertEquals(3, list.size());
        assertEquals(Arrays.asList(a, b, c), list);
        // Verify immutability
        try {
            list.add("delta");
            fail("Expected UnsupportedOperationException for add on populated list");
        } catch (UnsupportedOperationException ignored) {}
        try {
            list.set(0, "delta");
            fail("Expected UnsupportedOperationException for set on populated list");
        } catch (UnsupportedOperationException ignored) {}

        // 4. Ensure the returned list is a copy, not a view of the original array
        Integer[] source = new Integer[]{1, 2, 3};
        List<Integer> copied = CollectionUtilities.listOf(source);
        assertEquals(Arrays.asList(1, 2, 3), copied);
        // mutate source array after list creation
        source[0] = 99;
        // list must remain unchanged
        assertEquals(Integer.valueOf(1), copied.get(0));
        // also verify that the list is unmodifiable even after source changes
        try {
            copied.add(4);
            fail("Expected UnsupportedOperationException after source mutation");
        } catch (UnsupportedOperationException ignored) {}
    }
}
