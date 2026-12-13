package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_toArray_12_STest {

    @Test
    public void testToArray() {
        // Create an empty ConcurrentList and verify toArray returns an empty array
        ConcurrentList<String> list = new ConcurrentList<>();
        Object[] empty = list.toArray();
        assertEquals("Empty list should produce empty array", 0, empty.length);

        // Populate the list
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Verify the snapshot array contains the same elements in order
        Object[] snapshot = list.toArray();
        assertEquals("Snapshot array should have three elements", 3, snapshot.length);
        assertEquals("First element should be 'alpha'", "alpha", snapshot[0]);
        assertEquals("Second element should be 'beta'", "beta", snapshot[1]);
        assertEquals("Third element should be 'gamma'", "gamma", snapshot[2]);

        // Changing the returned array must not affect the original list
        snapshot[0] = "delta";
        assertEquals("List element at index 0 should remain 'alpha' after array mutation",
                "alpha", list.get(0));

        // Each call to toArray must return a new array instance
        Object[] secondSnapshot = list.toArray();
        assertNotSame("Each toArray call should return a distinct array instance",
                snapshot, secondSnapshot);
        assertEquals("Second snapshot should still reflect original list contents",
                "alpha", secondSnapshot[0]);
        assertEquals("Second snapshot should still reflect original list contents",
                "beta", secondSnapshot[1]);
        assertEquals("Second snapshot should still reflect original list contents",
                "gamma", secondSnapshot[2]);
    }
}
