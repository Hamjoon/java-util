package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_get_10_SBTest {

    @Test
    public void testGet() {
        // create a SealableList and populate it
        // Use the raw type because the generated signature for SealableList is not generic
        SealableList list = new SealableList();
        list.add("alpha");
        list.add("beta");

        // verify normal retrieval
        assertEquals("alpha", list.get(0));
        assertEquals("beta",  list.get(1));

        // sealing the list must not affect read‑only operations
        // The generated signature does not expose seal() directly on SealableList,
        // but the list implements the Sealable interface, so we invoke it via that.
        ((Sealable) list).seal();

        assertEquals("alpha", list.get(0));
        assertEquals("beta",  list.get(1));

        // verify that an out‑of‑range index throws the expected exception
        try {
            list.get(2);
            fail("Expected IndexOutOfBoundsException for index 2");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }
    }
}
