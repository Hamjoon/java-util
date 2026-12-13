package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_get_10_SBTest {

    @Test
    public void testGet() {
        // Create a SealableList and populate it
        SealableList<String> list = new SealableList<String>();
        list.add("alpha");
        list.add("beta");

        // Normal access before sealing
        assertEquals("alpha", list.get(0));
        assertEquals("beta",  list.get(1));

        // Seal the list – get should still work after sealing
        ((Sealable) list).seal();
        assertEquals("alpha", list.get(0));
        assertEquals("beta",  list.get(1));

        // Access with an out‑of‑range index must throw IndexOutOfBoundsException
        try {
            list.get(2);
            fail("Expected IndexOutOfBoundsException for index 2");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for index -1");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }
    }
}
