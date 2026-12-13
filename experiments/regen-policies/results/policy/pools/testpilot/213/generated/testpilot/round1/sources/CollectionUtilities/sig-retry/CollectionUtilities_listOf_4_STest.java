package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

public class CollectionUtilities_listOf_4_STest {

    @Test
    public void testListOf() {
        // 1. Normal usage with several elements
        List<String> list = CollectionUtilities.listOf("a", "b", "c");
        assertEquals(3, list.size());
        assertEquals("a", list.get(0));
        assertEquals("b", list.get(1));
        assertEquals("c", list.get(2));

        // 2. The returned list is expected to be unmodifiable – adding should throw
        assertThrows(UnsupportedOperationException.class, () -> list.add("d"));

        // 3. Null values are allowed and preserved
        List<Integer> listWithNull = CollectionUtilities.listOf(1, null, 3);
        assertEquals(3, listWithNull.size());
        assertEquals(Integer.valueOf(1), listWithNull.get(0));
        assertNull(listWithNull.get(1));
        assertEquals(Integer.valueOf(3), listWithNull.get(2));

        // 4. Empty var‑args produce an empty list (not null)
        List<Object> empty = CollectionUtilities.listOf();
        assertNotNull(empty);
        assertTrue(empty.isEmpty());

        // 5. The list must be a copy of the supplied array – later changes to the array
        //    must not affect the list contents.
        String[] source = {"x", "y"};
        List<String> fromArray = CollectionUtilities.listOf(source);
        assertEquals(2, fromArray.size());
        assertEquals("x", fromArray.get(0));
        assertEquals("y", fromArray.get(1));

        // mutate the original array
        source[0] = "changed";
        // the list should still contain the original value
        assertEquals("x", fromArray.get(0));
    }
}
