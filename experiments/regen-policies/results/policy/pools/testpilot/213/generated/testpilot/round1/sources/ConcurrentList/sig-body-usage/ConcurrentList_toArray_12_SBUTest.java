package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class ConcurrentList_toArray_12_SBUTest {

    @Test
    public void testToArray() {
        // Arrange: create a ConcurrentList and populate it
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Act: obtain a snapshot array
        Object[] snapshot = list.toArray();

        // Assert: the snapshot reflects the state at the time of the call
        assertEquals("Snapshot length should match list size", 3, snapshot.length);
        assertArrayEquals("Snapshot contents should match list order",
                new Object[]{"alpha", "beta", "gamma"}, snapshot);

        // Act: modify the list after taking the snapshot
        list.add("delta");

        // Assert: the previously obtained array must remain unchanged
        assertEquals("Snapshot length must remain unchanged after list mutation", 3, snapshot.length);
        assertEquals("Third element should still be 'gamma'", "gamma", snapshot[2]);

        // Act: obtain a second snapshot and verify it is a new array instance
        Object[] secondSnapshot = list.toArray();

        // Assert: the second snapshot reflects the updated list and is a different object
        assertNotSame("Each call to toArray should return a new array instance", snapshot, secondSnapshot);
        assertArrayEquals("Second snapshot should contain all four elements",
                new Object[]{"alpha", "beta", "gamma", "delta"}, secondSnapshot);
    }
}
