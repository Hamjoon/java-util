package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_toString_3_STest {

    @Test
    public void testToString() {
        // Empty list should produce "[]"
        ConcurrentList<Integer> empty = new ConcurrentList<>();
        assertEquals("[]", empty.toString());

        // List with several elements should produce a comma‑separated representation
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");
        assertEquals("[alpha, beta, gamma]", list.toString());

        // Verify that toString reflects a snapshot of the list at the time it was called
        String snapshot = list.toString();   // should be "[alpha, beta, gamma]"
        list.add("delta");
        assertEquals("[alpha, beta, gamma, delta]", list.toString());
        assertEquals("[alpha, beta, gamma]", snapshot);
    }
}
