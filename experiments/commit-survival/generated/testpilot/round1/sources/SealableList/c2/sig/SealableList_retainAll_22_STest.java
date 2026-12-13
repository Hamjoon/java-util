package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class SealableList_retainAll_22_STest {

    @Test
    public void testRetainAll() {
        // Create a SealableList and populate it
        SealableList<String> list = new SealableList<>();
        list.addAll(Arrays.asList("a", "b", "c"));

        // Prepare a collection that overlaps partially with the list
        Collection<String> retain = Arrays.asList("b", "c", "d");

        // retainAll should modify the list, return true and leave only the intersecting elements
        boolean changed = list.retainAll(retain);
        assertTrue("retainAll should report that the list was changed", changed);
        List<String> expected = Arrays.asList("b", "c");
        assertEquals("List should contain only the retained elements", expected, list);

        // Seal the list and verify that retainAll now throws IllegalStateException
        list.seal();
        try {
            list.retainAll(Arrays.asList("b"));
            fail("retainAll on a sealed list should throw IllegalStateException");
        } catch (IllegalStateException e) {
            // expected exception
        }
    }
}
