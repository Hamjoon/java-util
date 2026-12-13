package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_remove_26_STest {

    @Test
    public void testRemove() {
        // create a SealableList and populate it
        SealableList<String> list = new SealableList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // remove the element at index 1 and verify the returned value and list state
        String removed = list.remove(1);
        assertEquals("beta", removed);
        assertEquals(2, list.size());
        assertEquals("alpha", list.get(0));
        assertEquals("gamma", list.get(1));

        // attempt to remove an element with an out‑of‑range index and expect IndexOutOfBoundsException
        try {
            list.remove(5);
            fail("Expected IndexOutOfBoundsException for index 5");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        // seal the list and verify that further removals are prohibited
        list.seal();
        try {
            list.remove(0);
            fail("Expected IllegalStateException after the list has been sealed");
        } catch (IllegalStateException ignored) {
            // expected
        }
    }
}
