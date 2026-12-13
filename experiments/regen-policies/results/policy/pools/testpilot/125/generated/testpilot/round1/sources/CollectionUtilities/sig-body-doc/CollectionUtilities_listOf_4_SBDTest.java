package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

public class CollectionUtilities_listOf_4_SBDTest {

    @Test
    public void testListOf() {
        // 1. Normal usage – elements are present in the correct order
        List<String> list = CollectionUtilities.listOf("A", "B", "C");
        assertEquals("List should contain three elements", 3, list.size());
        assertEquals("First element should be 'A'", "A", list.get(0));
        assertEquals("Second element should be 'B'", "B", list.get(1));
        assertEquals("Third element should be 'C'", "C", list.get(2));

        // 2. The returned list must be unmodifiable
        try {
            list.add("D");
            fail("Expected UnsupportedOperationException because the list is unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // 3. Empty var‑args returns an unmodifiable empty list
        List<Integer> empty = CollectionUtilities.listOf();
        assertTrue("List should be empty", empty.isEmpty());

        // 4. Null array argument also returns the same empty list instance
        List<Integer> nullArray = CollectionUtilities.listOf((Integer[]) null);
        assertSame("Null array should return the same empty list instance", empty, nullArray);
    }
}
