package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;

public class SealableList_remove_26_SBTest {

    @Test
    public void testRemove() {
        // create a SealableList with three elements
        SealableList<String> list = new SealableList<>(new ArrayList<>(Arrays.asList("a", "b", "c")));

        // normal removal before sealing
        String removed = list.remove(1);               // should remove "b"
        assertEquals("b", removed);
        assertEquals(2, list.size());
        assertEquals("a", list.get(0));
        assertEquals("c", list.get(1));

        // seal the list and verify that remove now throws
        list.seal();
        try {
            list.remove(0);
            fail("Expected IllegalStateException when removing from a sealed list");
        } catch (IllegalStateException expected) {
            // expected exception
        }

        // ensure the list content is unchanged after the failed removal attempt
        assertEquals(2, list.size());
        assertEquals("a", list.get(0));
        assertEquals("c", list.get(1));
    }
}
