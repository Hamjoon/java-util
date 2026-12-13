package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_remove_19_SBTest {

    @Test
    public void testRemove() {
        // Prepare a list with known elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");
        list.add("delta");

        // Remove the element at index 1 ("beta")
        String removed = list.remove(1);
        assertEquals("beta", removed);

        // Verify the list size and order after removal
        assertEquals(3, list.size());
        assertEquals("alpha", list.get(0));
        assertEquals("gamma", list.get(1));
        assertEquals("delta", list.get(2));

        // Remove the first element and verify again
        String firstRemoved = list.remove(0);
        assertEquals("alpha", firstRemoved);
        assertEquals(2, list.size());
        assertEquals("gamma", list.get(0));
        assertEquals("delta", list.get(1));

        // Attempt to remove with an out‑of‑bounds index and expect an exception
        try {
            list.remove(10);
            fail("Expected IndexOutOfBoundsException for index 10");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        try {
            list.remove(-1);
            fail("Expected IndexOutOfBoundsException for index -1");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
