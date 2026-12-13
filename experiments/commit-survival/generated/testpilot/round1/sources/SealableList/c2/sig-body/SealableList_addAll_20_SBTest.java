package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class SealableList_addAll_20_SBTest {

    @Test
    public void testAddAll() {
        // ----- non‑sealed list: addAll should insert the collection at the given index -----
        SealableList<String> list = new SealableList<>();
        list.add("a");
        list.add("b");

        List<String> toAdd = Arrays.asList("x", "y");
        boolean changed = list.addAll(1, toAdd);

        assertTrue("addAll should report that the list was modified", changed);
        assertEquals("List size after addAll", 4, list.size());
        assertEquals("Element at index 0", "a", list.get(0));
        assertEquals("Element at index 1", "x", list.get(1));
        assertEquals("Element at index 2", "y", list.get(2));
        assertEquals("Element at index 3", "b", list.get(3));

        // ----- sealed list: addAll must throw IllegalStateException -----
        list.seal();
        try {
            list.addAll(0, Collections.singletonList("z"));
            fail("Expected IllegalStateException when calling addAll on a sealed list");
        } catch (IllegalStateException expected) {
            // expected exception – test passes
        }
    }
}
