package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_remove_20_SBTest {

    @Test
    public void testRemove() {
        // Arrange: create a list with known elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Act & Assert: remove an existing element
        boolean removedBeta = list.remove("beta");
        assertTrue("remove should return true for an element that exists", removedBeta);
        assertEquals("List size should decrease after removal", 2, list.size());
        assertFalse("Removed element should no longer be present", list.contains("beta"));

        // Act & Assert: attempt to remove a non‑existing element
        boolean removedDelta = list.remove("delta");
        assertFalse("remove should return false when the element is not present", removedDelta);
        assertEquals("List size should remain unchanged when removal fails", 2, list.size());

        // Act & Assert: remove null (list does not contain null)
        boolean removedNull = list.remove(null);
        assertFalse("remove should return false when removing null that is not present", removedNull);
        assertEquals("List size should remain unchanged after attempting to remove null", 2, list.size());

        // Add a null element and then remove it
        list.add(null);
        assertEquals("List size should be 3 after adding null", 3, list.size());
        boolean removedNullNow = list.remove(null);
        assertTrue("remove should return true when null element is present", removedNullNow);
        assertEquals("List size should decrease after removing null", 2, list.size());
        assertFalse("List should no longer contain null after removal", list.contains(null));
    }
}
