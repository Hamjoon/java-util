package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_indexOf_8_STest {

    @Test
    public void testIndexOf() {
        // Create a SealableList and populate it with a mixture of values, including null.
        SealableList<String> list = new SealableList<String>();
        list.add("alpha");
        list.add(null);
        list.add("beta");
        list.add("gamma");
        list.add("alpha"); // duplicate to test first‑occurrence behavior

        // Normal look‑ups
        assertEquals("First occurrence of \"alpha\" should be at index 0", 0, list.indexOf("alpha"));
        assertEquals("\"beta\" should be at index 2", 2, list.indexOf("beta"));
        assertEquals("\"gamma\" should be at index 3", 3, list.indexOf("gamma"));
        assertEquals("null should be found at index 1", 1, list.indexOf(null));

        // Element not present
        assertEquals("\"delta\" is not in the list, should return -1", -1, list.indexOf("delta"));
        assertEquals("A different null (still null) not present after removal should return -1",
                -1, new SealableList<String>().indexOf(null));

        // The SealableList implementation in this version does not expose a public seal()
        // method, so we only verify that indexOf works on a normal (unsealed) list.
        // If a sealing operation becomes available in the future, additional
        // assertions can be added here.
    }
}
