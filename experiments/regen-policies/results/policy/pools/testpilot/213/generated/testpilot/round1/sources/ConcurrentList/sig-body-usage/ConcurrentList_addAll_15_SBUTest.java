package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;

public class ConcurrentList_addAll_15_SBUTest {

    @Test
    public void testAddAll() {
        // Create an empty ConcurrentList
        ConcurrentList<String> list = new ConcurrentList<>();
        assertTrue("List should start empty", list.isEmpty());

        // 1. Add a non‑empty collection
        List<String> firstBatch = Arrays.asList("alpha", "beta", "gamma");
        boolean changed = list.addAll(firstBatch);
        assertTrue("addAll should return true when the list changes", changed);
        assertEquals("List size should reflect added elements", 3, list.size());
        assertEquals("alpha", list.get(0));
        assertEquals("beta",  list.get(1));
        assertEquals("gamma", list.get(2));

        // 2. Add an empty collection – should not modify the list
        List<String> empty = Collections.emptyList();
        boolean changedEmpty = list.addAll(empty);
        assertFalse("addAll should return false when adding an empty collection", changedEmpty);
        assertEquals("List size must remain unchanged after adding empty collection", 3, list.size());

        // 3. Add a collection containing null values – ConcurrentList is null‑safe
        List<String> withNull = Arrays.asList(null, "delta");
        boolean changedWithNull = list.addAll(withNull);
        assertTrue("addAll should return true when null elements are added", changedWithNull);
        assertEquals("List size should increase by the number of added elements", 5, list.size());
        assertNull("Element at index 3 should be null", list.get(3));
        assertEquals("delta", list.get(4));

        // 4. Verify that the original source collections are unchanged
        assertEquals(Arrays.asList("alpha", "beta", "gamma"), firstBatch);
        assertEquals(Arrays.asList(null, "delta"), withNull);

        // 5. Adding a null collection must throw NullPointerException
        try {
            list.addAll(null);
            fail("addAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}
