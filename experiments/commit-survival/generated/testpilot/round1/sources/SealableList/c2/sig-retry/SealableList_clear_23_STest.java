package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_clear_23_STest {

    @Test
    public void testClear() {
        // ----- Normal clear behavior -----
        SealableList<String> list = new SealableList<String>();
        list.add("alpha");
        list.add("beta");
        assertEquals("List should contain 2 elements before clear", 2, list.size());
        assertFalse("List should not be empty before clear", list.isEmpty());

        list.clear();

        assertTrue("List should be empty after clear", list.isEmpty());
        assertEquals("Size should be 0 after clear", 0, list.size());

        // ----- Clear on a sealed list should throw UnsupportedOperationException -----
        SealableList<String> sealed = new SealableList<String>();
        sealed.add("gamma");
        // Seal the list via the Sealable interface (the concrete class may not expose seal() directly)
        ((Sealable) sealed).seal(); // make the list immutable

        try {
            sealed.clear();
            fail("Calling clear() on a sealed SealableList should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Ensure the sealed list still contains its original element
        assertEquals("Sealed list should still contain its element after failed clear", 1, sealed.size());
        assertEquals("Sealed list element should remain unchanged", "gamma", sealed.get(0));
    }
}
