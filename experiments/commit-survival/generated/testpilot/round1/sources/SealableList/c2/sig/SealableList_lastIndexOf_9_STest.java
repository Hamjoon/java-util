package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_lastIndexOf_9_STest {

    @Test
    public void testLastIndexOf() {
        // Create a SealableList and populate it with duplicate values and a null.
        SealableList<String> list = new SealableList<>();
        list.add("alpha");   // index 0
        list.add("beta");    // index 1
        list.add("gamma");   // index 2
        list.add("beta");    // index 3 (second "beta")
        list.add(null);      // index 4
        list.add("alpha");   // index 5 (second "alpha")

        // Verify that lastIndexOf returns the index of the *last* occurrence.
        assertEquals("last index of \"alpha\" should be 5", 5, list.lastIndexOf("alpha"));
        assertEquals("last index of \"beta\" should be 3", 3, list.lastIndexOf("beta"));
        assertEquals("last index of null should be 4", 4, list.lastIndexOf(null));

        // Element that does not exist must yield -1.
        assertEquals("last index of a non‑existent element should be -1", -1, list.lastIndexOf("delta"));

        // Seal the list and ensure lastIndexOf still works on the immutable view.
        list.seal();
        assertEquals("after sealing, last index of \"alpha\" should still be 5", 5, list.lastIndexOf("alpha"));
        assertEquals("after sealing, last index of null should still be 4", 4, list.lastIndexOf(null));
    }
}
