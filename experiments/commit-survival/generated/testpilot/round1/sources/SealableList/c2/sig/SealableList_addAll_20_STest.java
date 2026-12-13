package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class SealableList_addAll_20_STest {

    @Test
    public void testAddAll() {
        // Create a SealableList with initial elements
        SealableList<String> list = new SealableList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Collection to be added
        List<String> toAdd = Arrays.asList("x", "y");

        // Perform addAll at index 1
        boolean changed = list.addAll(1, toAdd);

        // Verify the operation reports a change
        assertTrue(changed);
        // Verify size and order after insertion
        assertEquals(5, list.size());
        assertEquals("a", list.get(0));
        assertEquals("x", list.get(1));
        assertEquals("y", list.get(2));
        assertEquals("b", list.get(3));
        assertEquals("c", list.get(4));

        // Seal the list and ensure further modifications are prohibited
        list.seal();
        try {
            list.addAll(0, Collections.singletonList("z"));
            fail("Expected IllegalStateException when adding to a sealed list");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}
