package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_toArray_12_SUTest {

    @Test
    public void testToArray() {
        // ----- Empty list case -----
        ConcurrentList<String> empty = new ConcurrentList<>();
        Object[] emptyArray = empty.toArray();
        assertEquals("Empty list should produce an empty array", 0, emptyArray.length);

        // ----- Populate list and take snapshot -----
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(20);
        list.add(30);

        Object[] snapshot = list.toArray();

        // Verify snapshot size and order
        assertEquals("Snapshot should have three elements", 3, snapshot.length);
        assertArrayEquals("Snapshot contents must match the list at the time of toArray()", 
                          new Object[]{10, 20, 30}, snapshot);

        // ----- Mutate the list after snapshot -----
        list.add(40);                     // add a new element
        list.remove(Integer.valueOf(20)); // remove an existing element

        // The previously obtained array must remain unchanged
        assertArrayEquals("Array returned earlier must not reflect later modifications",
                          new Object[]{10, 20, 30}, snapshot);

        // A new call to toArray() should reflect the current state
        Object[] updated = list.toArray();
        assertArrayEquals("New array must reflect the list after modifications",
                          new Object[]{10, 30, 40}, updated);
    }
}
